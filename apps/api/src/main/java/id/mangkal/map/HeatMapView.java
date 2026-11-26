package id.mangkal.map;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import java.util.List;

public record HeatMapView(String modelVersion, ProductType product, DayType dayType, int hour, List<HeatCell> cells) {}
