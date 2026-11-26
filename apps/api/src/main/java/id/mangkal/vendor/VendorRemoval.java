package id.mangkal.vendor;

import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxQueue;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class VendorRemoval {

    private final JdbcClient jdbc;
    private final OutboxQueue outbox;

    VendorRemoval(JdbcClient jdbc, OutboxQueue outbox) {
        this.jdbc = jdbc;
        this.outbox = outbox;
    }

    void remove(UUID vendorId) {
        outbox.cancelPending(OutboxKeys.VENDOR, vendorId.toString());
        jdbc.sql("delete from conversations where vendor_id = :vendor")
                .param("vendor", vendorId)
                .update();
        jdbc.sql("delete from vendors where id = :vendor")
                .param("vendor", vendorId)
                .update();
    }
}
