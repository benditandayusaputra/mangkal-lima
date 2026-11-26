package id.mangkal.map;

import id.mangkal.common.ApiException;
import id.mangkal.common.MangkalProperties;
import id.mangkal.data.ActiveModel;
import id.mangkal.data.ModelVersionRegistry;
import id.mangkal.geo.H3Grid;
import id.mangkal.scoring.CategoryContribution;
import id.mangkal.scoring.Confidence;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import id.mangkal.scoring.ReasonBuilder;
import id.mangkal.scoring.ReasonContext;
import id.mangkal.scoring.ScoreFormula;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MapService {

    private static final List<String> ATTRIBUTIONS = List.of(
            "© OpenStreetMap contributors (ODbL)",
            "Foursquare Open Source Places (Apache 2.0)",
            "Overture Maps Foundation (CDLA Permissive 2.0)",
            "Data cuaca Open-Meteo (CC BY 4.0)");

    private final HeatLayerService layers;
    private final HeatRepository repository;
    private final ModelVersionRegistry versions;
    private final ActiveModel model;
    private final H3Grid grid;
    private final ReasonText reasonText;
    private final MangkalProperties properties;

    MapService(
            HeatLayerService layers,
            HeatRepository repository,
            ModelVersionRegistry versions,
            ActiveModel model,
            H3Grid grid,
            ReasonText reasonText,
            MangkalProperties properties) {
        this.layers = layers;
        this.repository = repository;
        this.versions = versions;
        this.model = model;
        this.grid = grid;
        this.reasonText = reasonText;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public MapMeta meta() {
        MangkalProperties.ServiceArea area = properties.serviceArea();
        return new MapMeta(
                Arrays.asList(ProductType.values()),
                Arrays.asList(DayType.values()),
                new BoundingBox(area.west(), area.south(), area.east(), area.north()),
                versions.scoredVersion(),
                properties.tileStyleUrl(),
                ATTRIBUTIONS);
    }

    @Transactional(readOnly = true)
    public HeatMapView heat(HeatQuery query) {
        HeatLayer layer = layers.layer(query.product(), query.dayType(), query.hour());
        return new HeatMapView(layer.modelVersion(), query.product(), query.dayType(), query.hour(), layer.cells());
    }

    @Transactional(readOnly = true)
    public CellExplanation explain(String cellHex, HeatQuery query) {
        if (!grid.isValid(cellHex)) {
            throw ApiException.notFound();
        }
        long cell = grid.fromHex(cellHex);
        int poiCount = repository.poiCount(cell).orElseThrow(ApiException::notFound);
        HeatLayer layer = layers.layer(query.product(), query.dayType(), query.hour());
        CellScore base = layer.baseOf(cell);
        CellQuality quality = layer.qualityOf(cell);
        ScoreFormula formula = model.formula();
        boolean isSupported = formula.isSupportedByReports(quality.reports(), poiCount);
        int competitorCount = competitorCount(cell, query);
        return new CellExplanation(
                cellHex,
                layer.scoreOf(cell).orElse(0),
                isSupported ? Confidence.DIDUKUNG_LAPORAN : Confidence.PERKIRAAN,
                reasons(query, base, competitorCount, isSupported && quality.meanRelative() > 0),
                components(formula, base, quality, competitorCount));
    }

    private List<String> reasons(HeatQuery query, CellScore base, int competitorCount, boolean isBackedByReports) {
        ReasonContext context = new ReasonContext(
                query.dayType(), query.hour(), base.components(), competitorCount, isBackedByReports, false);
        return reasonText.render(new ReasonBuilder().build(context), query.product());
    }

    private int competitorCount(long cell, HeatQuery query) {
        double radius = model.scoring().competition().radiusMeters();
        return repository.competitorsNear(cell, query.product().name(), radius).size();
    }

    private static List<ScoreComponent> components(
            ScoreFormula formula, CellScore base, CellQuality quality, int competitorCount) {
        List<ScoreComponent> components = new ArrayList<>();
        components.add(new ScoreComponent("DEMAND", base.demand()));
        components.add(new ScoreComponent("COMPETITORS", base.competitors()));
        components.add(new ScoreComponent("COMPETITOR_COUNT", competitorCount));
        components.add(new ScoreComponent("WEATHER_MULTIPLIER", 1));
        components.add(new ScoreComponent("EVENT_MULTIPLIER", 1));
        components.add(
                new ScoreComponent("QUALITY_HAT", formula.qualityHat(quality.reports(), quality.meanRelative())));
        components.add(new ScoreComponent("REPORTS", quality.reports()));
        for (CategoryContribution contribution : base.components()) {
            components.add(new ScoreComponent("POI_" + contribution.category().name(), contribution.value()));
        }
        return List.copyOf(components);
    }
}
