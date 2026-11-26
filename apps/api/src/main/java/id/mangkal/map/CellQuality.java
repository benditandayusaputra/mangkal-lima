package id.mangkal.map;

public record CellQuality(int reports, double meanRelative) {

    public static final CellQuality NONE = new CellQuality(0, 0);
}
