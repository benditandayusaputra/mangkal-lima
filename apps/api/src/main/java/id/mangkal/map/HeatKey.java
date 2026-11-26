package id.mangkal.map;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;

record HeatKey(String modelVersion, ProductType product, DayType dayType, int hour) {}
