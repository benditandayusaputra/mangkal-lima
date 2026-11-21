# Backend Mangkal (apps/api)

Baca juga `RULES.md` dan `SECURITY.md` di root. Rencana kerja dan checklist: `PLAN.md` di folder ini. Spesifikasi: `docs/prd.md` bagian 10 sampai 18.

Stack: Java 21, Spring Boot 4.1.x, Gradle Kotlin DSL, PostgreSQL 16 dengan PostGIS, Flyway, Spring Data JPA dengan Hibernate Spatial, `JdbcClient`, Spring Security, Spring Session JDBC, springdoc-openapi, Caffeine, Bucket4j, h3-java, GraphHopper, Testcontainers, ArchUnit, jqwik.

## Struktur

- Paket per modul di bawah `id.mangkal` sesuai pohon repo PRD bagian 11 (`common`, `auth`, `vendor`, `companion`, `admin`, `geo`, `scoring`, `planner`, `plan`, `map`, `report`, `conversation`, `channel.whatsapp`, `channel.simulator`, `voice`, `weather`, `jobs`, `data`, `evaluation`).
- Alur lapisan: controller ke service ke repository, tidak boleh melompat. Controller tipis dan hanya bicara DTO.
- `scoring` dan `planner` murni: tanpa `org.springframework..`, `jakarta.persistence..`, dan I/O. Diuji tanpa konteks Spring.
- Semua aturan lapisan ditulis sebagai test ArchUnit, dan build gagal bila dilanggar.

## Spring

- Constructor injection saja. Tanpa field injection dan tanpa Lombok.
- DTO adalah record dengan Bean Validation. Entitas JPA tidak pernah keluar dari service.
- Konfigurasi lewat record `@ConfigurationProperties` yang divalidasi. Tidak ada `@Value` yang tersebar.
- `@Transactional` hanya di service, dengan `readOnly = true` untuk baca. Tidak ada panggilan HTTP di dalam transaksi.
- Waktu selalu dari `Clock` yang di-inject (zona Asia/Jakarta). Jangan memanggil `now()` tanpa `Clock`, karena simulator dan test mengatur jam sendiri.
- Virtual threads aktif. Jangan membungkus I/O dengan `synchronized`; pakai `ReentrantLock` bila perlu kunci.
- Exception domain dipetakan ke `ProblemDetail` dengan properti `code` di satu `@RestControllerAdvice`. Tidak ada `catch (Exception)` kecuali di batas sistem. Respons tidak pernah memuat stack trace.
- Job `@Scheduled` idempoten. Semua efek samping keluar (WhatsApp, TTS) lewat `outbox_jobs`, tidak dikirim langsung dari job atau controller.
- `@NullMarked` di setiap `package-info.java`; `@Nullable` ditulis eksplisit.

## Persistensi

- Skema hanya lewat Flyway. Migrasi yang sudah diterapkan tidak pernah diubah; perubahan baru selalu berkas `V<n>__<deskripsi>.sql`.
- JPA untuk agregat. `JdbcClient` untuk kueri spasial berat, read model, dan muat massal. `COPY` atau batch 500 untuk tulis massal.
- Kolom spasial `geography(<tipe>, 4326)` dengan indeks GiST. Jarak memakai `ST_DWithin` dalam meter.
- Hindari N+1 dengan proyeksi DTO atau fetch join. Test integrasi endpoint daftar memeriksa jumlah kueri (maksimal 3).
- HikariCP maksimal 10 koneksi, `statement_timeout` 5 detik untuk API dan 120 detik untuk job.
- ID memakai UUID v7 yang dibuat di Java. Sel H3 disimpan sebagai `bigint`, dikirim ke API sebagai string hex.

## Keamanan khusus backend

- Webhook WhatsApp: HMAC-SHA256 atas body mentah dengan `WA_APP_SECRET`, bandingkan dengan `MessageDigest.isEqual`, idempoten per ID pesan.
- URL media: HMAC-SHA256 atas ID dan waktu kedaluwarsa, berlaku 1 jam.
- Sesi: ID diganti saat login, 8 jam untuk admin dan pendamping, 30 hari untuk pedagang.
- Rate limit Bucket4j sesuai PRD bagian 18, dengan galat `RATE_LIMITED` dan header `Retry-After`.
- Passkey memakai `http.webAuthn(...)` dan repositori JDBC bawaan Spring Security; verifikasi WebAuthn tidak pernah ditulis sendiri. `rpId` dan origin dari `APP_BASE_URL` tanpa wildcard. Nama pengguna WebAuthn sama dengan `app_users.id`.
- Actuator hanya membuka `health`. Header keamanan dan CSP sesuai PRD bagian 18.

## Test

- Unit untuk logika murni tanpa Spring. `@WebMvcTest` untuk controller beserta aturan keamanannya. Integrasi dengan Testcontainers `postgis/postgis` lewat kelas dasar `PostgisContainerTest` (satu container dipakai bersama).
- Nama test edge case `EC_<ID>_<Nama>` sesuai PRD bagian 20. Pola Arrange-Act-Assert, satu perilaku per test.
- Uji properti jqwik untuk `scoring` dan `planner`.
- Test snapshot kontrak: `openapi.json` dari aplikasi harus sama dengan `docs/api/openapi.json`. Bila endpoint berubah, jalankan `./gradlew :api:exportOpenApi` dan sertakan perubahannya di commit yang sama.

## Perintah

```bash
docker compose up -d db
./gradlew :api:bootRun --args='--spring.profiles.active=dev'
./gradlew check
./gradlew :api:test --tests '*Planner*'
./gradlew :api:exportOpenApi
./gradlew :api:evaluate
./gradlew :api:bundleApp
```
