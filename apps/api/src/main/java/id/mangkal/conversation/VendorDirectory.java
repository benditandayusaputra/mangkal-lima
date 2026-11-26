package id.mangkal.conversation;

import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class VendorDirectory {

    private final JdbcClient jdbc;

    VendorDirectory(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<UUID> byPhone(String phoneE164) {
        return jdbc.sql("select id from vendors where wa_phone_e164 = :phone and status = 'ACTIVE' limit 1")
                .param("phone", phoneE164)
                .query(UUID.class)
                .optional();
    }

    Optional<Contact> contact(UUID vendorId) {
        return jdbc.sql("""
                        select v.nickname, v.wa_phone_e164,
                               exists (select 1 from consents c where c.vendor_id = v.id and c.kind = 'WHATSAPP'
                                       and c.revoked_at is null) as whatsapp
                        from vendors v where v.id = :vendor and v.status = 'ACTIVE'
                        """)
                .param("vendor", vendorId)
                .query((rs, row) ->
                        new Contact(rs.getString("nickname"), rs.getString("wa_phone_e164"), rs.getBoolean("whatsapp")))
                .optional();
    }

    record Contact(String nickname, @Nullable String phone, boolean hasWhatsappConsent) {

        Optional<String> whatsappNumber() {
            return hasWhatsappConsent ? Optional.ofNullable(phone) : Optional.empty();
        }
    }
}
