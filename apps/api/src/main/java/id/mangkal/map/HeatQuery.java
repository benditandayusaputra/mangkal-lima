package id.mangkal.map;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.ProductType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record HeatQuery(
        @NotNull ProductType product,
        @NotNull DayType dayType,
        @NotNull @Min(0) @Max(23) Integer hour) {}
