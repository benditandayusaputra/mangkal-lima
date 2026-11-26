# Mangkal

Jadwal harian dan titik singgah per jam untuk pedagang keliling, dikirim lewat WhatsApp atau dibuka di mode lansia, lalu belajar dari laporan Ramai, Biasa, dan Sepi. Spesifikasi lengkap ada di `docs/prd.md`.

## Menjalankan backend

Prasyarat: Java 21 dan Docker (untuk test Testcontainers).

1. Salin `.env.example` menjadi `.env` di root repo lalu isi nilainya. Berkas `.env` dikecualikan Git dan dibaca otomatis oleh Spring Boot.
2. Bila basis data berada di server lain, buka tunnel SSH di terminal terpisah:

   ```bash
   ./deploy/db-tunnel.sh
   ```

   Skrip membaca `SSH_HOST`, `SSH_PORT`, `SSH_USER`, `SSH_PASSWORD`, `SSH_REMOTE_DB_HOST`, `SSH_REMOTE_DB_PORT`, dan `TUNNEL_LOCAL_PORT` dari `.env`, lalu meneruskan `127.0.0.1:TUNNEL_LOCAL_PORT` ke PostgreSQL di server. `DB_URL` di `.env` menunjuk ke port lokal itu.
3. Untuk basis data lokal, cukup `docker compose up -d db`.
4. Jalankan aplikasi:

   ```bash
   ./gradlew :api:bootRun --args='--spring.profiles.active=dev'
   ```

   Flyway menerapkan migrasi saat start. Kontrak API ada di `http://localhost:8080/api/v1/openapi.json`.

## Data awal

Peta dan jadwal butuh sel H3, POI, dan titik singgah. Letakkan CSV hasil pipeline di `data/seed/` lalu jalankan dengan `SEED_ON_START=true`:

| Berkas | Kolom |
| --- | --- |
| `cells.csv` | `cell` (H3 hex resolusi 9), `kelurahan`, `in_service_area` |
| `pois.csv` | `source`, `source_id`, `name`, `category`, `competes_with`, `lat`, `lng` |
| `stop_points.csv` | `kind`, `label`, `lat`, `lng`, `osm_way_id`, `sheltered`, `capacity` |
| `holidays.csv` | `day`, `name`, `kind` |

Setelah seed dimuat, admin memicu perhitungan skor dasar lewat `POST /api/v1/admin/jobs/BASE_SCORES` (atau tunggu job pukul 02.00), lalu jadwal hari ini lewat `POST /api/v1/admin/jobs/DAILY_PLANS`.

## Pemeriksaan

```bash
./gradlew check
./gradlew :api:exportOpenApi
```

`check` menjalankan Spotless, Checkstyle, Error Prone dengan NullAway, ArchUnit, unit test, uji properti jqwik, dan uji integrasi Testcontainers PostGIS.

## Atribusi data

© OpenStreetMap contributors (ODbL), Foursquare Open Source Places (Apache 2.0), Overture Maps Foundation (CDLA Permissive 2.0), dan data cuaca Open-Meteo (CC BY 4.0). Daftar kata sandi umum di `apps/api/src/main/resources/security/common-passwords.txt` berasal dari SecLists (MIT).
