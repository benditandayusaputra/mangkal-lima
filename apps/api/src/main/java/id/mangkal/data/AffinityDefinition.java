package id.mangkal.data;

import id.mangkal.scoring.PoiCategory;
import id.mangkal.scoring.ProductType;
import java.util.Map;

record AffinityDefinition(Map<ProductType, Map<PoiCategory, Double>> affinity) {}
