package id.mangkal.scoring;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public final class ProductAffinity {

    private final Map<ProductType, Map<PoiCategory, Double>> weights = new EnumMap<>(ProductType.class);

    public ProductAffinity(Map<ProductType, Map<PoiCategory, Double>> table) {
        for (ProductType product : ProductType.values()) {
            Map<PoiCategory, Double> byCategory = new EnumMap<>(PoiCategory.class);
            for (PoiCategory category : PoiCategory.values()) {
                Double weight = table.getOrDefault(product, Map.of()).get(category);
                if (weight == null) {
                    throw new IllegalArgumentException("Missing affinity for " + product + " and " + category);
                }
                byCategory.put(category, weight);
            }
            weights.put(product, byCategory);
        }
    }

    public double weight(ProductType product, PoiCategory category) {
        return Objects.requireNonNull(
                Objects.requireNonNull(weights.get(product)).get(category));
    }
}
