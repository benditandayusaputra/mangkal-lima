package id.mangkal.data;

import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.PoiCategory;
import id.mangkal.scoring.ProductType;
import org.jspecify.annotations.Nullable;

record PoiPoint(long cell, PoiCategory category, @Nullable ProductType competesWith, GeoPoint location) {}
