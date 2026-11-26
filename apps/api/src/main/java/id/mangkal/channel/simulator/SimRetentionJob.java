package id.mangkal.channel.simulator;

import id.mangkal.common.Jakarta;
import id.mangkal.vendor.VendorService;
import java.time.Clock;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class SimRetentionJob {

    private final SimRepository sessions;
    private final VendorService vendors;
    private final Clock clock;

    SimRetentionJob(SimRepository sessions, VendorService vendors, Clock clock) {
        this.sessions = sessions;
        this.vendors = vendors;
        this.clock = clock;
    }

    @Scheduled(cron = "0 */15 * * * *", zone = "Asia/Jakarta")
    void purgeExpired() {
        for (UUID vendorId : sessions.expiredDemoVendors(Jakarta.now(clock))) {
            vendors.removeDemo(vendorId);
        }
    }
}
