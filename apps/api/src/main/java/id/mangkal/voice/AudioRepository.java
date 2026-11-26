package id.mangkal.voice;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AudioRepository {

    private final JdbcClient jdbc;

    AudioRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    void insert(AudioAsset asset) {
        jdbc.sql("""
                insert into audio_assets (id, plan_id, path, duration_ms, created_at, expires_at)
                values (:id, :plan, :path, :duration, :createdAt, :expiresAt)
                """)
                .param("id", asset.id())
                .param("plan", asset.planId())
                .param("path", asset.path())
                .param("duration", asset.durationMs())
                .param("createdAt", asset.createdAt())
                .param("expiresAt", asset.expiresAt())
                .update();
    }

    Optional<AudioAsset> latestFor(UUID planId, OffsetDateTime now) {
        return jdbc.sql("""
                        select id, plan_id, path, duration_ms, created_at, expires_at from audio_assets
                        where plan_id = :plan and expires_at > :now order by created_at desc limit 1
                        """)
                .param("plan", planId)
                .param("now", now)
                .query(AudioAsset.class)
                .optional();
    }

    Optional<AudioAsset> byId(UUID id) {
        return jdbc.sql(
                        "select id, plan_id, path, duration_ms, created_at, expires_at from audio_assets where id = :id")
                .param("id", id)
                .query(AudioAsset.class)
                .optional();
    }

    Optional<String> nicknameOfPlanVendor(UUID planId) {
        return jdbc.sql("select v.nickname from daily_plans p join vendors v on v.id = p.vendor_id where p.id = :plan")
                .param("plan", planId)
                .query(String.class)
                .optional();
    }

    List<AudioAsset> expired(OffsetDateTime now) {
        return jdbc.sql(
                        "select id, plan_id, path, duration_ms, created_at, expires_at from audio_assets where expires_at <= :now")
                .param("now", now)
                .query(AudioAsset.class)
                .list();
    }

    Optional<String> providerMediaId(UUID id) {
        return jdbc.sql("select provider_media_id from audio_assets where id = :id and provider_media_id is not null")
                .param("id", id)
                .query(String.class)
                .optional();
    }

    void setProviderMediaId(UUID id, String providerMediaId) {
        jdbc.sql("update audio_assets set provider_media_id = :media where id = :id")
                .param("id", id)
                .param("media", providerMediaId)
                .update();
    }

    void delete(UUID id) {
        jdbc.sql("delete from audio_assets where id = :id").param("id", id).update();
    }
}
