# Rencana Backend (Spring Boot)

Jalur backend memegang `apps/api`, migrasi basis data, `data/` (pipeline dan seed), dan `deploy/`. Rujukan utamanya PRD bagian 10 sampai 18. Jadwal bersama dan aturan integrasi ada di `docs/plan.md`.

**Cara menandai.** Ganti `- [ ]` menjadi `- [x]` di commit yang sama dengan pekerjaannya, dan hanya bila definisi selesai di bawah terpenuhi. Tugas yang baru sebagian tetap `- [ ]`; bila perlu, pecah menjadi sub-checklist di bawahnya. Tugas non-kode dicentang oleh pemiliknya. Baris "Selesai bila" dicentang terakhir, setelah semua tugas milestone itu tercentang dan gerbangnya di `docs/plan.md` lulus.

**Definisi selesai untuk setiap tugas backend**

- Ada test unit atau integrasi untuk perilaku baru, termasuk edge case PRD bagian 20 yang relevan (nama test `EC_<ID>_<Nama>` sesuai PRD bagian 11)
- `./gradlew check` hijau: Spotless, Checkstyle, Error Prone dengan NullAway, ArchUnit, dan semua test
- `docs/api/openapi.json` diperbarui bila endpoint berubah
- Tidak ada komentar di kode, nilai rahasia di repo, atau kueri N+1

## B0. Fondasi (Sabtu 21 November malam)

- [x] **B0.1 Proyek Gradle.** `settings.gradle.kts` di root dengan `rootProject.name = "mangkal-lima"` memetakan proyek `:api` ke `apps/api`. Java 21 toolchain dan Spring Boot 4.1.x. Dependency: web, security, session-jdbc, data-jpa, validation, actuator, flyway (core dan postgresql), driver postgresql, hibernate-spatial, `com.uber:h3`, springdoc-openapi, caffeine, bucket4j, jspecify, spring-security-webauthn. Test: testcontainers (postgresql), archunit, jqwik. Plugin: Spotless (palantir-java-format), Checkstyle, Error Prone dengan NullAway untuk paket `id.mangkal`.
- [x] **B0.2 Struktur modul.** Paket per modul di bawah `id.mangkal` mengikuti pohon repo PRD bagian 11. Aturan lapisan dari tabel clean code PRD bagian 11 langsung ditulis sebagai test ArchUnit: `scoring` dan `planner` murni tanpa Spring dan JPA, controller tidak memanggil repository, entitas tidak keluar dari service, tidak ada siklus antar modul.
- [x] **B0.3 Basis data lokal.** `docker-compose.yml` di root berisi `postgis/postgis:16-3.4` dengan port 5432 yang hanya terbuka di localhost. `V1__init.sql` disalin persis dari PRD bagian 12, `V2` membuat skema Spring Session. Kelas dasar `PostgisContainerTest` dipakai semua uji integrasi dengan satu container bersama.
- [x] **B0.4 Kerangka keamanan.** `SecurityFilterChain` sesuai matriks RBAC PRD bagian 18, Argon2id, Spring Session JDBC dengan cookie `MANGKAL_SESSION`, `CookieCsrfTokenRepository`, header keamanan dan CSP, satu `@RestControllerAdvice` yang menghasilkan problem+json, dan filter rate limit Bucket4j (aturannya diisi di B3).
- [x] **B0.5 Kontrak v0.** Controller stub untuk API-01 sampai API-63 dengan DTO record dan validasi lengkap, semuanya mengembalikan 501. Task `exportOpenApi` menulis `docs/api/openapi.json` dan test snapshot membandingkannya. Contoh JSON PRD bagian 13 disimpan di `docs/api/examples/`.
- [ ] **B0.6 Spike GraphHopper (maksimal 90 menit).** Potong ekstrak OSM Indonesia dari Geofabrik menjadi Jakarta Selatan dengan osmium, bangun graf dengan tiga custom model (`graphhopper/gerobak.json`, `sepeda.json`, `motor.json`), ukur waktu muat dan memori. Bila `graphhopper-core` bentrok dengan dependency Boot 4 (terutama Jackson), pakai fallback: container `graphhopper-web` terpisah dan adapter HTTP untuk `TravelTimeService` di modul `geo`. Keputusannya dicatat sebagai ADR-08 di PRD bagian 10.
- [x] **B0.7 CI.** `.github/workflows/ci.yml` job `api`: Java 21, cache Gradle, `./gradlew check`. Dependabot untuk Gradle, npm, dan GitHub Actions. Sesuai `SECURITY.md` bagian 11: action dipin ke SHA, `permissions: contents: read`, gitleaks, dan dependency locking Gradle.
- [ ] **B0.8 Non-kode (malam ini juga).** Buat akun Meta developer dan nomor tes WhatsApp, ajukan empat template PRD bagian 9 karena persetujuannya butuh waktu, lalu daftarkan sampai 5 nomor penerima tes.

- [ ] **Selesai bila:** `./gradlew check` hijau, `/actuator/health` UP terhadap PostGIS lokal, `openapi.json` v0 ada di repo, keputusan spike tercatat, dan template sudah diajukan.

## B1. Data dan skor (Minggu 22 November)

- [ ] **B1.1 Wawancara lapangan (pagi).** Hasilnya masuk `data/eval/interviews.csv` dengan format PRD bagian 17. Profil jam dan kecocokan dagangan di `model/*.yml` disesuaikan dengan temuan (D-07).
- [ ] **B1.2 Pipeline data.** Sebagian: `make -C data all` membuat seed Jakarta Selatan (langkah 1 sampai 6) dari OSM dan Overture lewat DuckDB. Foursquare masuk lewat tempat Overture yang bersumber Foursquare; dump lengkap FSQ OS Places belum dipakai karena butuh token Hugging Face. `data/prep` (Python, DuckDB, h3, osmium) menjalankan langkah 1 sampai 8 PRD bagian 17 lewat `make -C data all`, lalu menghasilkan CSV di `data/seed/` beserta `data_version`.
- [ ] **B1.3 Seed loader.** Pemuat seed di modul `data` berjalan bila `SEED_ON_START=true`, memuat CSV lewat `COPY` (CopyManager), idempoten terhadap `data_version`, satu transaksi per tabel.
- [ ] **B1.4 Paket `scoring` murni.** Permintaan Huff, kompetisi sejenis, okupansi, pengali cuaca dan acara, faktor kualitas, Empirical Bayes, persentil panas, dan aturan keyakinan dari PRD bagian 14. Selain uji unit, ada uji properti jqwik: tambah POI tidak menurunkan permintaan, tambah pesaing tidak menaikkan skor, `q̂` bernilai 0 bila `n` = 0, dan skor panas selalu 0 sampai 100.
- [ ] **B1.5 `BaseScoreJob`.** Berjalan pukul 02.00 dan bisa dipicu admin. Menghitung sekitar 936 ribu baris dengan virtual threads per jenis dagangan, menulis ke tabel staging lewat `COPY`, lalu menukarnya ke `cell_base_score` dalam satu transaksi dan mencatat `model_versions`. Targetnya di bawah 60 detik.
- [ ] **B1.6 Endpoint peta.** API-30 sampai API-33 di modul `map` dengan cache Caffeine berkunci versi model. Sel H3 dikirim sebagai string hex.
- [ ] **B1.7 Evaluasi awal.** `./gradlew :api:evaluate` dijalankan pada data wawancara untuk mendapat angka M1 dan M2 pertama.
- [ ] **B1.8 Deploy pertama.** `deploy/docker-compose.prod.yml` dan `deploy/Caddyfile` dipasang di VPS supaya URL sudah hidup sejak awal.

- [ ] **Selesai bila:** `/api/v1/map/heat` mengembalikan data asli untuk 6 jenis dagangan dengan p95 di bawah 300 ms, URL produksi hidup, dan angka evaluasi awal ada.

## B2. Perencana rute (Senin 23 November malam)

- [ ] **B2.1 `TravelTimeService` di modul `geo`.** Matriks waktu tempuh rumah dan kandidat dengan implementasi GraphHopper (tertanam atau HTTP, sesuai ADR-08), profil gerobak, sepeda, dan motor, CH/LM aktif, dibulatkan ke slot 30 menit dan di-cache per hari.
- [ ] **B2.2 Penyaring kandidat.** Hanya titik singgah terdaftar (`stop_points` dan `partner_spots`) dalam jangkauan kendaraan (gerobak 1 km, sepeda 3 km, motor 6 km), dengan aturan PRD bagian 15. Cukup satu kueri spasial yang memakai indeks GiST.
- [ ] **B2.3 Paket `planner` murni.** DP orienteering dengan jendela waktu per slot 30 menit (PRD bagian 15): batas jumlah titik per kendaraan, minimal tinggal 60 menit, λ 15%, rute cadangan, titik coba, dan urutan keadilan `hash(vendor_id, date)`. Test: EC-02, EC-03, EC-04, EC-06.
- [ ] **B2.4 `DailyPlanJob` dan `ReplanService` (modul `plan`).** Job pukul 04.30 memproses pedagang sesuai urutan keadilan dengan virtual threads dan idempoten per tanggal (indeks unik sebagian untuk jadwal ACTIVE). `ReplanService` menjadi satu pintu untuk semua pemicu buat ulang.
- [ ] **B2.5 Endpoint jadwal.** Jadwal hari ini dan penjelasan titik dari kelompok API-10 sampai API-17. Simulator memakai jalur yang sama.
- [ ] **B2.6 Bekukan kontrak v1.** Perbarui `docs/api/openapi.json` dan contohnya, beri tag `contract-v1`, lalu kabari jalur frontend.

- [ ] **Selesai bila:** p95 pembuatan jadwal per pedagang di bawah 800 ms, semua edge case di atas lulus, dan tag `contract-v1` ada.

## B3. Auth, API pengguna, percakapan, simulator (Selasa 24 November malam)

- [ ] **B3.1 Auth (API-01 sampai API-05).** Pendaftaran pedagang, tautan masuk (32 byte dari `SecureRandom`, base64url, disimpan sebagai SHA-256, berlaku 15 menit, sekali pakai), login pendamping dan admin dengan Argon2id, sesi pedagang 30 hari, logout, dan endpoint profil sesi. Test: EC-01, EC-18.
- [ ] **B3.2 API pedagang (API-10 sampai API-17).** Profil, lokasi rumah, jam kerja, jadwal hari ini, laporan per titik, Libur, Habis, dan cabut persetujuan. Test: EC-16, EC-17, EC-27.
- [ ] **B3.3 API pendamping (API-20 sampai API-23).** Daftar pedagang dampingan, pendaftaran berbantuan, detail pedagang, kirim ulang tautan masuk. Setiap akses ke sumber daya milik orang lain mengembalikan 404 (EC-19).
- [ ] **B3.4 Inti percakapan (modul `conversation`).** Antarmuka `MessagingChannel` dan `ConversationService` dengan state `NEW`, `AWAIT_VOICE`, `CONFIRM_PROFILE`, `AWAIT_HOME_LOCATION`, `ACTIVE` serta ID tombol PRD bagian 16. State machine diuji tanpa Spring.
- [ ] **B3.5 Simulator (API-40 sampai API-44, modul `channel/simulator`).** `SimulatorChannel` mengimplementasikan `MessagingChannel`. Sesi dengan persona Pak Darto, Bu Narti, atau Mas Rian, kirim pesan atau tombol, majukan jam simulasi lewat `Clock` yang bisa diatur per sesi, dan ambil transkrip. Batas 10 sesi per jam per IP, retensi 2 jam. Test: EC-23, EC-24.
- [ ] **B3.6 Rate limit.** Aturan Bucket4j per kelompok endpoint sesuai tabel keamanan PRD bagian 18, dengan galat `RATE_LIMITED` dan header `Retry-After`.
- [ ] **B3.7 Passkey (FR-48 sampai FR-51).** `http.webAuthn(...)` dari `spring-security-webauthn` dengan `rpId` dan `allowedOrigins` dari `APP_BASE_URL` (ditambah `http://localhost:5173` hanya di profil `dev`), `JdbcPublicKeyCredentialUserEntityRepository` dan `JdbcUserCredentialRepository` di atas migrasi `V3`, nama pengguna WebAuthn sama dengan `app_users.id`. API-08 untuk daftar, ganti label, dan hapus passkey; API-25 untuk pendamping; reset oleh superadmin di API-57. Login admin dengan kata sandi ditolak `PASSKEY_REQUIRED` setelah admin punya passkey. Test: daftar dan masuk passkey dengan Spring Session JDBC aktif (objek WebAuthn harus tersimpan di sesi tanpa galat serialisasi), EC-32, EC-34, EC-35.

- [ ] **Selesai bila:** `/coba` berjalan satu hari penuh terhadap backend asli, ada test matriks RBAC (setiap peran dicoba ke setiap kelompok endpoint), test IDOR lulus, dan passkey bisa didaftarkan lalu dipakai masuk.

## B4. WhatsApp, outbox, penjadwal, TTS (Rabu 25 November malam)

- [ ] **B4.1 Webhook (API-60 dan API-61, modul `channel/whatsapp`).** GET memverifikasi `hub.verify_token` dengan `WA_VERIFY_TOKEN`. POST memverifikasi `X-Hub-Signature-256` (HMAC-SHA256 atas body mentah dengan `WA_APP_SECRET`, dibandingkan dengan `MessageDigest.isEqual`), idempoten per ID pesan, membalas 200 secepatnya, dan memproses lewat outbox. Test: EC-10, EC-11.
- [ ] **B4.2 `WhatsAppChannel`.** Klien Cloud API untuk template dengan header lokasi, pesan interaktif dengan maksimal 3 tombol, dan teks biasa. Host hanya `graph.facebook.com`, timeout koneksi 5 detik dan baca 10 detik, tanpa retry di dalam klien karena retry diurus outbox.
- [ ] **B4.3 `OutboxWorker` (modul `jobs`).** Mengambil `outbox_jobs` dengan `FOR UPDATE SKIP LOCKED`, mencegah ganda lewat `dedupe_key`, retry sampai 5 kali dengan backoff, mengecek jendela 24 jam sebelum `ASK_REPORT`, dan membatasi 6 pesan bisnis per hari. Test: EC-12, EC-13, EC-30.
- [ ] **B4.4 Penjadwal.** Template pagi pukul 05.00, pengingat 15 menit sebelum pindah, dan `ASK_REPORT` setelah setiap titik. Semuanya hanya membuat baris outbox; pengiriman tetap lewat worker. Zona waktu Asia/Jakarta.
- [ ] **B4.5 TTS dan media (modul `voice`).** Google TTS dengan keluaran OGG_OPUS disimpan di `audio_assets`, disajikan lewat URL bertanda tangan API-62 (HMAC atas ID dan waktu kedaluwarsa), retensi 7 hari. Bila TTS gagal, tombol Dengarkan membalas teks jadwal (EC-15).
- [ ] **B4.6 Pilot (non-kode).** Daftarkan 5 pedagang lewat akun pendamping dan pastikan nomor mereka terdaftar sebagai penerima tes.

- [ ] **Selesai bila:** satu putaran pesan nyata berhasil di nomor tes (template pagi, tombol Dengarkan, laporan), test outbox dengan Testcontainers lulus, dan test webhook memakai tanda tangan asli.

## B5. Laporan, pembelajaran, cuaca, acara, admin (Kamis 26 November malam)

- [ ] **B5.1 Laporan (modul `report`).** Dari tombol WhatsApp `REPORT:{stopId}:{1,0,-1}` dan dari API `/p`. Unik per (`vendor_id`, `plan_stop_id`), bobot laporan berulang mengikuti EC-08. Test: EC-07, EC-08, EC-09.
- [ ] **B5.2 Kualitas sel.** `cell_quality` dihitung ulang dengan Empirical Bayes setiap ada laporan dan setiap malam. Label `DIDUKUNG_LAPORAN` mengikuti aturan keyakinan PRD bagian 14 (EC-21).
- [ ] **B5.3 Cuaca (modul `weather`).** Job Open-Meteo per jam mengisi `weather_hourly`. Bila gagal, pengali bernilai 1,0 dan alasan tidak menyebut cuaca (EC-14).
- [ ] **B5.4 Acara dan hari libur.** CRUD admin untuk `events` dan `holidays`, jenis hari `HOLIDAY` (EC-20).
- [ ] **B5.5 Buat ulang jadwal.** Setiap 2 jam dari 06.30 sampai 18.30, ditambah pemicu acara baru, Libur, dan Habis lewat `ReplanService`. Jadwal yang sudah terkirim memakai versi model lama sampai ada pemicu (EC-28).
- [ ] **B5.6 API admin (API-50 sampai API-57).** Zona dengan unggahan GeoJSON maksimal 2 MB yang divalidasi utuh sebelum disimpan (EC-26), titik singgah, acara, moderasi laporan, picu job, dan riwayat evaluasi. Setiap aksi admin tercatat di `audit_logs`.
- [ ] **B5.7 STT (opsional).** Chirp untuk pendaftaran suara. Dilewati bila D-03 belum beres.
- [ ] **B5.8 Ekstraksi profil (opsional).** `LlmProfileExtractor` memakai `LLM_BASE_URL`, `LLM_MODEL`, dan `LLM_API_KEY`, dengan fallback pengurai berbasis aturan. Nama penyedia tidak muncul di kode.
- [ ] **B5.9 Alasan dan riwayat kunjungan (FR-52 sampai FR-56).** Migrasi `V4`, `PATCH` alasan di API-12, tombol `REASON`, `VISIT_HERE`, dan `DAY` di `ConversationService`, aturan `counts_for_quality` dan `competition_feedback` (PRD bagian 14), `VisitCloseJob` pukul 23.30, API-18, API-19, API-24, dan pekerjaan outbox `ASK_DAY_OUTCOME`. Test: EC-37 sampai EC-40, EC-42.
- [ ] **B5.10 Analisis rekomendasi (FR-57 sampai FR-59).** `AnalysisJob` Senin 03.30 dan picu manual, kueri kalibrasi dan titik meleset dengan `JdbcClient`, snapshot `analysis_reports`, ekspor CSV tanpa identitas pedagang, API-58, API-59, dan `analysis_actions` yang dibaca mesin skor. Test: EC-41, ditambah satu uji integrasi dengan data pilot buatan yang sengaja berisi titik meleset.

- [ ] **Selesai bila:** laporan dari WhatsApp mengubah `q̂` dan jadwal berikutnya, acara baru dari admin langsung membuat ulang jadwal yang terdampak, audit log terisi, alasan Sepi diperlakukan sesuai PRD bagian 14, dan API-58 menemukan titik meleset di data uji.

## B6. Freeze dan pengerasan (Jumat 27 November malam)

Fitur dibekukan sejak awal malam. Mulai saat ini yang boleh masuk hanya perbaikan.

- [ ] **B6.1 Keamanan.** Telusuri checklist `SECURITY.md` bagian 14 dan tabel secure coding PRD bagian 18 satu per satu, lalu jalankan ZAP baseline terhadap staging: header dan CSP, actuator hanya `health`, masking nomor telepon dan token di log, OWASP Dependency-Check tanpa temuan tinggi, container berjalan sebagai non-root, `.env.example` tanpa nilai.
- [ ] **B6.2 Performa.** Jalankan k6 untuk `/api/v1/map/heat` dan `/api/v1/me/plan`. Cek N+1 lewat statistik Hibernate di test (maksimal 3 kueri per endpoint daftar). Jalankan `EXPLAIN ANALYZE` untuk kueri spasial utama dan tambahkan indeks bila perlu.
- [ ] **B6.3 Evaluasi.** `./gradlew :api:evaluate` menulis `docs/eval/report-2026-11-27.md` berisi M1, M2, M6, dan M13 sampai M15 beserta dua pembanding, ditambah snapshot laporan analisis dari data pilot. Angkanya dipakai di proposal.
- [ ] **B6.4 Deploy produksi.** Tag `v1.0.0`, build image, deploy ke VPS, jalankan smoke test `@smoke` terhadap URL produksi.
- [ ] **B6.5 Cadangan.** `pg_dump` manual, lalu satu kali uji pulih ke basis data kosong di laptop.
- [ ] **B6.6 README.** Cara menjalankan, akun demo pendamping, atribusi data (OSM, Overture, Foursquare OS Places, Open-Meteo), dan lisensi.

- [ ] **Selesai bila:** CI hijau di `main`, smoke test produksi hijau, uji pulih berhasil, dan README lengkap.

## B7. Submit (Sabtu 28 November pagi)

- [ ] Pastikan semua cabang sudah digabung dan `main` hijau.
- [ ] Pastikan repo publik, URL produksi hidup, dan `/coba` serta `/peta` bisa dibuka tanpa login.
- [ ] Unduh cadangan terakhir ke laptop.
- [ ] Isi formulir pengumpulan sesuai checklist PRD bagian 21.

Minggu 29 dan Senin 30 hanya untuk perbaikan yang ditemukan setelah submit. Setiap deploy ulang tetap melewati CI dan smoke test.
