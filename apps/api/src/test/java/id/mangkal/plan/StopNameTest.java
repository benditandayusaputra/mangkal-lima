package id.mangkal.plan;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StopNameTest {

    @Test
    void leadingPositionBecomesDetail() {
        StopName name = StopName.of("depan SD Tebet Barat 01");

        assertThat(name.place()).isEqualTo("SD Tebet Barat 01");
        assertThat(name.whereabouts()).containsExactly("depan SD Tebet Barat 01");
    }

    @Test
    void nearbyLandmarkIsItsOwnDetail() {
        StopName name = StopName.of("ujung Gang Mawar dekat masjid");

        assertThat(name.place()).isEqualTo("Gang Mawar");
        assertThat(name.whereabouts()).containsExactly("ujung Gang Mawar", "dekat masjid");
    }

    @Test
    void relationAfterThePlaceIsKept() {
        StopName name = StopName.of("Gang Kenanga belakang puskesmas");

        assertThat(name.place()).isEqualTo("Gang Kenanga");
        assertThat(name.whereabouts()).containsExactly("belakang puskesmas");
    }

    @Test
    void plainNameStaysAsIs() {
        StopName name = StopName.of("taman lingkungan RW 05");

        assertThat(name.place()).isEqualTo("Taman lingkungan RW 05");
        assertThat(name.whereabouts()).isEmpty();
    }
}
