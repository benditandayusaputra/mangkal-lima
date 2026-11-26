package id.mangkal.conversation;

import java.time.LocalDate;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class DayOutcomeLookup {

    private final JdbcClient jdbc;

    DayOutcomeLookup(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    boolean exists(UUID vendorId, LocalDate date) {
        return jdbc.sql("select exists (select 1 from day_outcomes where vendor_id = :vendor and day = :day)")
                .param("vendor", vendorId)
                .param("day", date)
                .query(Boolean.class)
                .single();
    }
}
