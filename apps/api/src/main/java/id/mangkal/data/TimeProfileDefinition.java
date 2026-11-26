package id.mangkal.data;

import id.mangkal.scoring.DayType;
import id.mangkal.scoring.PoiCategory;
import id.mangkal.scoring.TimeProfiles;
import id.mangkal.scoring.TimeProfiles.HourWindow;
import java.util.List;
import java.util.Map;

record TimeProfileDefinition(double outsideWindow, Map<PoiCategory, Map<DayType, List<HourWindow>>> profiles) {

    TimeProfiles toProfiles() {
        TimeProfiles.Builder builder = TimeProfiles.builder(outsideWindow);
        profiles.forEach((category, byDay) -> byDay.forEach(
                (dayType, windows) -> windows.forEach(window -> builder.window(category, dayType, window))));
        return builder.build();
    }
}
