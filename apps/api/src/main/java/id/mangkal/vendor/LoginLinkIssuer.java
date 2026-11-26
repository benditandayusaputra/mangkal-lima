package id.mangkal.vendor;

import id.mangkal.auth.IssuedLink;
import id.mangkal.auth.LoginLinkService;
import id.mangkal.common.Jakarta;
import id.mangkal.common.RateLimitPolicy;
import id.mangkal.common.RateLimiter;
import id.mangkal.jobs.MessageTemplate;
import id.mangkal.jobs.NewOutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxKind;
import id.mangkal.jobs.OutboxQueue;
import java.time.Clock;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginLinkIssuer {

    private final VendorService vendors;
    private final LoginLinkService links;
    private final RateLimiter limiter;
    private final OutboxQueue outbox;
    private final Clock clock;

    LoginLinkIssuer(
            VendorService vendors, LoginLinkService links, RateLimiter limiter, OutboxQueue outbox, Clock clock) {
        this.vendors = vendors;
        this.links = links;
        this.limiter = limiter;
        this.outbox = outbox;
        this.clock = clock;
    }

    @Transactional
    public LoginLinkView issue(UUID vendorId) {
        VendorDetail vendor = vendors.detail(vendorId);
        IssuedLink link = links.issue(vendors.userIdOf(vendorId));
        boolean isSent = vendor.waPhone() != null && vendors.canReceiveWhatsapp(vendorId);
        if (isSent) {
            limiter.consume(RateLimitPolicy.LOGIN_LINK_PER_PHONE, String.valueOf(vendor.waPhone()));
            outbox.enqueue(new NewOutboxJob(
                    OutboxKind.SEND_TEMPLATE,
                    Map.of(
                            OutboxKeys.VENDOR,
                            vendorId.toString(),
                            OutboxKeys.TEMPLATE,
                            MessageTemplate.LOGIN_LINK.name(),
                            OutboxKeys.LINK_URL,
                            link.token()),
                    Jakarta.now(clock),
                    null));
        }
        return new LoginLinkView(link.url(), QrSvg.of(link.url()), link.expiresAt(), isSent);
    }
}
