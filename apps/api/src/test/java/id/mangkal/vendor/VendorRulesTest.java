package id.mangkal.vendor;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.mangkal.common.ApiException;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class VendorRulesTest {

    @Test
    void EC_04_ShiftShorterThanAnHourIsRejected() {
        assertThatThrownBy(() -> VendorRules.requireWorkWindow(LocalTime.of(6, 0), LocalTime.of(6, 45)))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void EC_03_OvernightShiftIsAccepted() {
        assertThatCode(() -> VendorRules.requireWorkWindow(LocalTime.of(18, 0), LocalTime.of(2, 0)))
                .doesNotThrowAnyException();
    }
}
