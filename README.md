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

Peta dan jadwal butuh sel H3, POI, dan titik singgah. CSV hasil pipeline sudah ada di `data/seed/` untuk Jakarta Selatan. Jalankan API dengan `SEED_ON_START=true` untuk memuatnya:

| Berkas | Kolom |
| --- | --- |
| `cells.csv` | `cell` (H3 hex resolusi 9), `kelurahan`, `in_service_area` |
| `pois.csv` | `source`, `source_id`, `name`, `category`, `competes_with`, `lat`, `lng` |
| `stop_points.csv` | `kind`, `label`, `lat`, `lng`, `osm_way_id`, `sheltered`, `capacity` |
| `holidays.csv` | `day`, `name`, `kind` |

Saat seed dengan `data_version` baru dimuat, skor dasar langsung dihitung ulang (sekitar satu menit). Jadwal hari ini untuk pedagang yang sudah terdaftar dibuat job pukul 04.30, atau dipicu admin lewat `POST /api/v1/admin/jobs/DAILY_PLANS`.

Untuk membuat ulang seed (butuh Python 3, `osmium-tool`, dan paket di `data/prep/requirements.txt`):

```bash
pip install -r data/prep/requirements.txt
make -C data all
make -C data test
```

Langkahnya: unduh ekstrak Pulau Jawa dari Geofabrik, potong ke kotak Jakarta Selatan dengan `osmium extract`, lalu `data/prep/build_seed.py` membuat sel H3 wilayah layanan (ditambah sel penyangga 600 m yang ditandai `in_service_area=false` supaya POI di perbatasan tetap dihitung), POI, dan titik singgah sesuai aturan PRD bagian 17. POI berasal dari tag OSM (`data/prep/category_map.csv`) dan tempat Overture rilis `2026-11-18.0` (`data/prep/fetch_overture.py`, kategori lewat `data/prep/category_map_overture.csv`, hanya yang `confidence` minimal 0,5 dan tidak tutup). Tempat Overture yang bersumber Foursquare disimpan dengan sumber `FSQ` dan ID Foursquare aslinya. Duplikat lintas sumber (kategori sama, jarak di bawah 30 m, nama mirip) dibuang dengan prioritas OSM, lalu Overture, lalu Foursquare. Label titik mengutamakan patokan dari OSM. Memuat seed baru mengganti semua POI hasil seed dan menonaktifkan titik OSM yang tidak ada lagi. `holidays.csv` disalin dari SKB 3 Menteri Nomor 1497, 2, dan 5 Tahun 2025 (libur nasional dan cuti bersama 2026). Data peta © OpenStreetMap contributors (ODbL), Overture Maps Foundation (CDLA Permissive 2.0), dan Foursquare Open Source Places (Apache 2.0).

## Pemeriksaan

```bash
./gradlew check
./gradlew :api:exportOpenApi
```

`check` menjalankan Spotless, Checkstyle, Error Prone dengan NullAway, ArchUnit, unit test, uji properti jqwik, dan uji integrasi Testcontainers PostGIS.

## Atribusi data

© OpenStreetMap contributors (ODbL), Foursquare Open Source Places (Apache 2.0), Overture Maps Foundation (CDLA Permissive 2.0), dan data cuaca Open-Meteo (CC BY 4.0). Daftar kata sandi umum di `apps/api/src/main/resources/security/common-passwords.txt` berasal dari SecLists (MIT).
