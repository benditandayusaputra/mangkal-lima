package id.mangkal.plan;

import java.time.OffsetDateTime;

record OccupiedSlot(long cell, OffsetDateTime startsAt, OffsetDateTime endsAt) {

    boolean covers(OffsetDateTime at) {
        return !at.isBefore(startsAt) && at.isBefore(endsAt);
    }
}
