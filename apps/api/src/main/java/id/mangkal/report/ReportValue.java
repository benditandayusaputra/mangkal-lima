package id.mangkal.report;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(enumAsRef = true)
public enum ReportValue {
    RAMAI(1),
    BIASA(0),
    SEPI(-1);

    private final int score;

    ReportValue(int score) {
        this.score = score;
    }

    public int score() {
        return score;
    }

    public static ReportValue fromScore(int score) {
        for (ReportValue value : values()) {
            if (value.score == score) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown report score " + score);
    }
}
