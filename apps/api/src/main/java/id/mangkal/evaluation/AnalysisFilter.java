package id.mangkal.evaluation;

import id.mangkal.scoring.ProductType;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;

record AnalysisFilter(
        LocalDate from,
        LocalDate to,
        @Nullable ProductType product,
        @Nullable String area) {

    static AnalysisFilter of(AnalysisQuery query) {
        return new AnalysisFilter(query.from(), query.to(), query.product(), query.area());
    }

    MapSqlParameterSource parameters() {
        return new MapSqlParameterSource()
                .addValue("from", from)
                .addValue("to", to)
                .addValue("product", product == null ? null : product.name())
                .addValue("area", area == null ? null : area.strip());
    }
}
