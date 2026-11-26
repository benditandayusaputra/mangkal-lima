package id.mangkal.plan;

import static org.assertj.core.api.Assertions.assertThat;

import id.mangkal.common.Jakarta;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;

class WorkWindowTest {

    private static final WorkWindow.SlotRules RULES = new WorkWindow.SlotRules(30, 24);
    private static final LocalDate DATE = LocalDate.of(2026, 11, 25);

    @Test
    void EC_03_OvernightShiftCrossesIntoNextDate() {
        WorkWindow window = WorkWindow.of(DATE, LocalTime.of(18, 0), LocalTime.of(2, 0), RULES);

        assertThat(window.slots()).isEqualTo(16);
        assertThat(Jakarta.local(window.end()).toLocalDate()).isEqualTo(DATE.plusDays(1));
        assertThat(Jakarta.local(window.end()).toLocalTime()).isEqualTo(LocalTime.of(2, 0));
    }

    @Test
    void longShiftIsCappedAtMaximumSlots() {
        WorkWindow window = WorkWindow.of(DATE, LocalTime.of(5, 0), LocalTime.of(23, 0), RULES);

        assertThat(window.slots()).isEqualTo(24);
    }

    @Test
    void replanWindowStartsAtNextSlotBoundary() {
        WorkWindow window = WorkWindow.of(DATE, LocalTime.of(6, 0), LocalTime.of(12, 0), RULES);

        WorkWindow later = window.startingAt(Jakarta.at(DATE, LocalTime.of(8, 10)));

        assertThat(Jakarta.local(later.start()).toLocalTime()).isEqualTo(LocalTime.of(8, 30));
        assertThat(later.end()).isEqualTo(window.end());
    }
}
