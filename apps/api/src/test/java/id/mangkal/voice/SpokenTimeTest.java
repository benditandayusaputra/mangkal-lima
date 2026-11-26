package id.mangkal.voice;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class SpokenTimeTest {

    @Test
    void readsTimesTheWayPeopleSayThem() {
        assertThat(SpokenTime.of(LocalTime.of(6, 0))).isEqualTo("jam enam pagi");
        assertThat(SpokenTime.of(LocalTime.of(18, 30))).isEqualTo("jam setengah tujuh malam");
        assertThat(SpokenTime.of(LocalTime.of(13, 0))).isEqualTo("jam satu siang");
        assertThat(SpokenTime.of(LocalTime.of(12, 0))).isEqualTo("jam dua belas siang");
    }
}
