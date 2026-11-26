package id.mangkal.voice;

import id.mangkal.common.Jakarta;
import id.mangkal.plan.PlanStopView;
import id.mangkal.plan.PlanView;
import id.mangkal.scoring.HourBucket;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;

final class AudioScript {

    private static final List<String> ORDINALS = List.of("pertama", "kedua", "ketiga", "keempat");

    private AudioScript() {}

    static String of(String nickname, PlanView plan) {
        List<String> sentences = new ArrayList<>();
        sentences.add("Selamat " + periodOf(plan) + ", " + nickname + ".");
        sentences.add("Hari ini ada " + plan.stops().size() + " titik.");
        IntStream.range(0, plan.stops().size())
                .forEach(index -> sentences.add(stopSentence(index, plan.stops().get(index))));
        sentences.add("Semoga laris, ya.");
        return String.join(" ", sentences);
    }

    static String asText(String nickname, PlanView plan) {
        List<String> lines = new ArrayList<>();
        lines.add(nickname + ", jadwal hari ini:");
        plan.stops().forEach(stop -> lines.add(stop.start() + " sampai " + stop.end() + ": " + stop.label()));
        return String.join("\n", lines);
    }

    private static String periodOf(PlanView plan) {
        return plan.stops().stream()
                .findFirst()
                .map(stop -> HourBucket.of(Jakarta.parseClockTime(stop.start()).getHour())
                        .name()
                        .toLowerCase(Locale.ROOT))
                .orElse("pagi");
    }

    private static String stopSentence(int index, PlanStopView stop) {
        String ordinal = index < ORDINALS.size() ? ORDINALS.get(index) : "berikutnya";
        String time = SpokenTime.of(Jakarta.parseClockTime(stop.start()));
        String reason =
                stop.reasons().isEmpty() ? "" : ", karena " + stop.reasons().get(0);
        return "Titik " + ordinal + " di " + stop.label() + ", mulai " + time + reason + ".";
    }
}
