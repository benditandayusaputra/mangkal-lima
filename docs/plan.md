# Mangkal: Rencana Implementasi (ringkasan dan integrasi)

Dokumen ini berpasangan dengan checklist per jalur: `apps/api/PLAN.md` dan `apps/app/PLAN.md`. Spesifikasi lengkap ada di `docs/prd.md`.

## Jadwal bersama dan gerbang integrasi

Pekerjaan dibagi menjadi dua jalur yang berjalan paralel: Backend (Spring Boot) dan Frontend (SvelteKit). Keduanya bertemu di satu kontrak OpenAPI dan satu basis data PostgreSQL yang hanya disentuh backend. Setiap malam ada gerbang integrasi. Hari berikutnya baru dimulai setelah gerbang itu lulus, atau setelah cut line PRD bagian 4 diterapkan.

Asumsi kapasitas: Sabtu dan Minggu dipakai sehari penuh. Senin sampai Jumat ada sekitar 4 jam malam (19.00 sampai 23.00). Target submit Sabtu 28 November pagi, karena nilai seri dimenangkan oleh pengumpul yang lebih awal. Minggu 29 dan Senin 30 hanya cadangan untuk perbaikan, tanpa fitur baru.

| Hari | Backend | Frontend | Gerbang (lulus bila) |
| --- | --- | --- | --- |
| Sab 21 malam | B0 Fondasi | F0 Fondasi | G0: `docs/api/openapi.json` v0 ada, `npm run gen:api` hijau, `/actuator/health` UP dengan PostGIS lokal |
| Min 22 | B1 Data dan skor (pagi: wawancara lapangan) | F1 Landing dan `/peta` | G1: `/peta` memakai `/api/v1/map/heat` asli, deploy pertama hidup di VPS |
| Sen 23 malam | B2 Perencana rute, kontrak v1 dibekukan | F2 Mode lansia `/p`, alasan Sepi, riwayat (dengan mock) | G2: tag `contract-v1` ada, `/p` pindah dari mock ke API asli tanpa mengubah komponen |
| Sel 24 malam | B3 Auth dan passkey, API pengguna, percakapan, simulator | F3 Simulator `/coba` | G3: satu hari simulasi penuh di `/coba` terhadap backend asli |
| Rab 25 malam | B4 WhatsApp, outbox, penjadwal, TTS | F4 Masuk (passkey), daftar, pendamping | G4: tautan masuk dari WhatsApp membuka `/p`, passkey bisa didaftarkan dan dipakai masuk; pilot 5 pedagang dimulai |
| Kam 26 malam | B5 Laporan dan alasan, riwayat, analisis, cuaca, acara, admin | F5 Admin dan analisis, tentang data, privasi | G5: laporan dari `/p` dan WhatsApp mengubah skor dan jadwal berikutnya, alasan Sepi tersimpan, riwayat tampil, dan `/admin/analisis` berisi data |
| Jum 27 malam | B6 Freeze dan pengerasan | F6 Aksesibilitas, performa, uji lansia | G6: CI hijau di `main`, smoke test produksi hijau, laporan evaluasi ada |
| Sab 28 pagi | B7 Submit | F7 Submit | G7: checklist pengumpulan PRD bagian 21 tercentang semua |

Di luar dua jalur ini ada wawancara lapangan Minggu 22 pagi, pilot Rabu 25 sampai Jumat 27, serta proposal dan video yang mulai Kamis 26. Pemilik masing-masing ditetapkan lewat D-02.

Bila sebuah gerbang meleset lebih dari satu malam, terapkan cut line PRD bagian 4 sesuai urutannya. Tanggal submit tidak digeser.

## Cara backend dan frontend tersambung

Prinsipnya: satu basis data, satu kontrak, satu origin.

**Satu basis data.** PostgreSQL 16 dengan PostGIS adalah satu-satunya penyimpanan, untuk data domain, sesi (Spring Session JDBC), antrean (`outbox_jobs`), dan cache tabel. Skema hanya berubah lewat migrasi Flyway di `apps/api/src/main/resources/db/migration`. Frontend tidak pernah terhubung ke basis data. Semua akses lewat `/api/v1`.

**Satu kontrak.**

- Sumber kebenarannya adalah controller dan DTO record di Spring. springdoc menghasilkan `openapi.json`, lalu `./gradlew :api:exportOpenApi` menyalinnya ke `docs/api/openapi.json`. Test snapshot gagal bila keduanya berbeda.
- Kontrak v0 (Sabtu 21): semua endpoint API-01 sampai API-63 sudah ada sebagai stub yang mengembalikan 501 dengan DTO lengkap, jadi frontend bisa langsung mulai.
- Frontend menjalankan `npm run gen:api` untuk membuat `src/lib/api/schema.d.ts`, lalu memanggil API lewat `openapi-fetch`. Tipe tidak pernah ditulis ulang dengan tangan.
- Contoh respons di `docs/api/examples/*.json` dipakai dua kali: sebagai mock MSW di frontend dan sebagai fixture uji kontrak di backend. Dengan begitu mock tidak bisa melenceng dari respons asli.
- Setelah tag `contract-v1` (Senin 23), hanya perubahan tambahan yang boleh (field opsional baru, endpoint baru). Perubahan yang memecah wajib dicatat di `docs/api/CHANGELOG.md` dan disepakati kedua jalur.

**Satu origin.** Di produksi, Spring menyajikan hasil build SvelteKit dari classpath `static/` lewat `./gradlew :api:bundleApp`, jadi cookie sesi dan CSRF tidak butuh CORS. Saat pengembangan, Vite mem-proxy `/api`, `/media`, `/webhooks`, `/webauthn`, dan `/login/webauthn` ke `localhost:8080`.

| Titik sambung | Aturan | Pemilik |
| --- | --- | --- |
| Enum | Diambil dari skema OpenAPI (`ProductType`, `VehicleType`, `Role`, `PlanStatus`, `StopRoute`, `Confidence`, `ReportValue`, `ZoneType`), tidak diketik ulang di frontend | BE |
| Galat | `application/problem+json` dengan field `code`. `src/lib/api/errors.ts` memetakan `code` ke kunci pesan di `src/lib/i18n/id.json`. Kode baru wajib ikut ditambahkan ke peta itu | BE menambah, FE memetakan |
| Sesi | Cookie `MANGKAL_SESSION` (HttpOnly, Secure, SameSite=Lax) | BE |
| CSRF | Frontend membaca cookie `XSRF-TOKEN` dan mengirim header `X-XSRF-TOKEN` untuk semua metode selain GET | FE |
| Passkey | Endpoint bawaan Spring Security (`/webauthn/**`, `/login/webauthn`) berada di luar `/api/v1` dan tidak muncul di OpenAPI; frontend memanggilnya lewat `src/lib/auth/passkey.ts` dengan cookie dan header CSRF yang sama | BE dan FE |
| Waktu | ISO 8601 dengan offset `+07:00` (Asia/Jakarta), jam dalam format `HH:mm`; tampilan memakai `Intl.DateTimeFormat('id-ID')` | BE dan FE |
| Koordinat | GeoJSON dengan urutan `[lon, lat]`, SRID 4326. Sel H3 dikirim sebagai string hex karena bigint tidak aman di JavaScript | BE dan FE |
| Paginasi | `?page=&size=` dengan maksimum 100; respons berisi `items` dan `total` | BE |
| Audio | URL bertanda tangan dan berbatas waktu dari API; frontend tidak menyusun URL media sendiri | BE |

**Pengembangan lokal**

```bash
docker compose up -d db
./gradlew :api:bootRun --args='--spring.profiles.active=dev'
cd apps/app && npm run dev
```

Profil `dev` memuat seed dari `data/seed` bila `SEED_ON_START=true`. Untuk mengerjakan frontend tanpa backend, jalankan `VITE_API_MOCK=1 npm run dev`.

**Smoke test bersama.** Uji Playwright bertanda `@smoke` dijalankan di CI terhadap image aplikasi lengkap, lalu sekali lagi terhadap produksi setelah deploy:

1. `/peta` memuat heatmap
2. `/coba` menyelesaikan satu hari simulasi
3. Tautan masuk membuka `/p` yang berisi jadwal hari ini
4. Laporan dari `/p` tersimpan dan tidak ganda
5. Admin menambah zona larangan, lalu titik di dalamnya hilang dari jadwal berikutnya
6. Pedagang mendaftarkan passkey, keluar, lalu masuk lagi dengan passkey (authenticator virtual)
7. Laporan Sepi dengan alasan Banyak saingan muncul di `/p/riwayat` dan di `/admin/analisis`

## Cara kerja

- Dua jalur berjalan paralel: satu di `apps/api`, satu di `apps/app`. Masing-masing mengikuti `RULES.md` di root dan `RULES.md` di foldernya.
- Satu milestone sama dengan satu cabang (`be/b2-planner`, `fe/f2-lansia`). Cabang digabung ke `main` setelah CI hijau.
- Setiap tugas dikerjakan dengan urutan yang sama: baca bagian PRD yang dirujuk, tulis test edge case dulu, implementasi, lalu jalankan `./gradlew check` atau `npm run check && npm run lint && npm run test`, lalu centang tugasnya di `PLAN.md`.
- Pesan commit memakai Gitmoji dalam bahasa Inggris dan menyebut pekerjaan nyata, misalnya `✨ add time window planner`, `🗃️ add initial PostGIS schema`, `✅ cover overnight shift edge cases`, `🔒️ verify webhook signatures`, `⚡️ cache base scores per model version`, `🐛 fix duplicate report on double tap`.
- Identitas commit memakai nama dan email pemilik repo, tanpa trailer tambahan.
