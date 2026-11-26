package id.mangkal.map;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import java.util.List;

public record MapMeta(
        List<ProductType> products,
        List<DayType> dayTypes,
        BoundingBox bounds,
        String modelVersion,
        String tileStyleUrl,
        List<String> attributions) {}
