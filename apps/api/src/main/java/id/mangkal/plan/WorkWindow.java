package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

record WorkWindow(OffsetDateTime start, int slots, int slotMinutes) {

    static WorkWindow of(LocalDate date, LocalTime from, LocalTime to, SlotRules rules) {
        OffsetDateTime start = Jakarta.at(date, from);
        OffsetDateTime end = to.isAfter(from) ? Jakarta.at(date, to) : Jakarta.at(date.plusDays(1), to);
        long minutes = Duration.between(start, end).toMinutes();
        int slots = (int) Math.min(rules.maxSlots(), minutes / rules.slotMinutes());
        return new WorkWindow(start, slots, rules.slotMinutes());
    }

    OffsetDateTime slotStart(int slot) {
        return start.plusMinutes((long) slot * slotMinutes);
    }

    OffsetDateTime end() {
        return slotStart(slots);
    }

    WorkWindow startingAt(OffsetDateTime earliest) {
        if (!earliest.isAfter(start)) {
            return this;
        }
        long elapsed = Duration.between(start, earliest).toMinutes();
        int skipped = (int) Math.min(slots, (elapsed + slotMinutes - 1) / slotMinutes);
        return new WorkWindow(slotStart(skipped), slots - skipped, slotMinutes);
    }

    record SlotRules(int slotMinutes, int maxSlots) {}
}
