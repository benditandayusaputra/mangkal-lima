package id.mangkal.voice;

import id.mangkal.scoring.HourBucket;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

final class SpokenTime {

    private static final List<String> NUMBERS = List.of(
            "dua belas",
            "satu",
            "dua",
            "tiga",
            "empat",
            "lima",
            "enam",
            "tujuh",
            "delapan",
            "sembilan",
            "sepuluh",
            "sebelas");
    private static final int TWELVE = 12;
    private static final int HALF_HOUR = 30;

    private SpokenTime() {}

    static String of(LocalTime time) {
        HourBucket period = HourBucket.of(time.getHour());
        String periodWord = period.name().toLowerCase(Locale.ROOT);
        if (time.getMinute() == HALF_HOUR) {
            return "jam setengah " + NUMBERS.get((time.getHour() + 1) % TWELVE) + " " + periodWord;
        }
        String hour = "jam " + NUMBERS.get(time.getHour() % TWELVE);
        String minutes = time.getMinute() == 0 ? "" : " lewat " + time.getMinute() + " menit";
        return hour + minutes + " " + periodWord;
    }
}
