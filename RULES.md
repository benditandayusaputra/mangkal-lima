# Mangkal

Website PWA yang memberi pedagang keliling jadwal harian dan titik singgah per jam, dikirim lewat WhatsApp atau dibuka di mode lansia, lalu belajar dari laporan Ramai, Biasa, dan Sepi. Karya lomba SEVENT X Software Development kategori Website (SDG 8, target 8.3). Area MVP: Jakarta Selatan, 6 jenis dagangan. Target submit Sabtu 28 November 2026 pagi.

Nama teknis aplikasi adalah `mangkal-lima`: nama repo, `rootProject.name` di Gradle, nama image Docker, dan nama project Docker Compose. Paket frontend bernama `mangkal-lima-app`. Nama produk yang tampil ke pengguna tetap "Mangkal".

## Peta dokumen

| Berkas | Isi |
| --- | --- |
| `SECURITY.md` | Aturan keamanan lengkap, checklist review, dan cara melaporkan celah |
| `docs/prd.md` | PRD dan spesifikasi teknis. Sumber kebenaran untuk FR, NFR, rute (bagian 8), konten (9), arsitektur (10), struktur repo dan clean code (11), skema basis data (12), API (13), skor (14), perencana (15), WhatsApp dan simulator (16), data (17), keamanan (18), aksesibilitas dan performa (19), uji dan edge case (20), deploy (21) |
| `docs/plan.md` | Jadwal bersama, gerbang integrasi harian, cara backend dan frontend tersambung |
| `apps/api/PLAN.md` | Checklist milestone backend B0 sampai B7, dicentang saat tugas selesai |
| `apps/app/PLAN.md` | Checklist milestone frontend F0 sampai F7, dicentang saat tugas selesai |
| `docs/api/openapi.json`, `docs/api/examples/`, `docs/api/CHANGELOG.md` | Kontrak API, contoh respons, catatan perubahan kontrak |
| `docs/eval/` | Laporan evaluasi model |
| `docs/ui-ux.md` | Standar UI/UX: warna dan tema, tipografi, tata letak, komponen, ikon, ilustrasi, gerak, aksesibilitas, microcopy, dan checklist sebelum merge |
| `referensi_desain/index.html` | Acuan tampilan 17 layar (pedagang, publik, pendamping, admin). Buka di browser. Hanya acuan visual: implementasi tetap Svelte dengan token sendiri |
| `apps/api/RULES.md`, `apps/app/RULES.md` | Aturan khusus tiap jalur |

Folder yang tidak tercantum di struktur repo PRD bagian 11 bukan bagian proyek dan diabaikan.

## Cara kerja

- Satu sesi kerja mengerjakan satu tugas milestone (misalnya B2.3). Baca bagian PRD yang dirujuk tugas itu sebelum menulis kode.
- Urutan: test untuk perilaku dan edge case PRD bagian 20 dulu, lalu implementasi, lalu jalankan semua pemeriksaan.
- Setelah tugas selesai dan semua pemeriksaan hijau, centang tugas itu di `PLAN.md` foldernya pada commit yang sama. Jangan mencentang tugas yang baru sebagian.
- Bila PRD, rencana, dan kode tidak cocok, PRD yang berlaku. Laporkan ketidakcocokannya, jangan diam-diam menyimpang.
- Bila waktu tidak cukup, ikuti urutan cut line PRD bagian 4. Jangan menggeser tanggal submit.
- Kontrak API dibekukan di tag `contract-v1`. Setelah itu hanya perubahan tambahan; perubahan yang memecah dicatat di `docs/api/CHANGELOG.md`.
- Satu basis data saja: PostgreSQL 16 dengan PostGIS. Tidak ada Redis, broker, atau basis data kedua. Frontend tidak pernah menyentuh basis data.
- Jangan membaca `.env`, `.env.*`, atau `secrets/`. Rahasia hanya lewat variabel lingkungan.

## Aturan kode bersama

### Clean code

- Tidak ada komentar di kode (termasuk Javadoc, JSDoc, dan kode yang dikomentari). Nama harus menjelaskan maksud.
- Method atau fungsi maksimal 30 baris dan 4 parameter (lebih dari itu pakai record atau objek). Kelas maksimal 300 baris. Komponen Svelte maksimal 200 baris, logikanya dipindah ke `*.svelte.ts`.
- Cyclomatic complexity maksimal 10, nesting maksimal 3. Pakai guard clause.
- Tanpa angka ajaib. Parameter model ada di `apps/api/src/main/resources/model/*.yml`, sisanya konstanta bernama.
- Immutable sebagai default: record dan field `final` di Java, `const` dan `readonly` di TypeScript.
- Tanpa null yang tak terduga: JSpecify `@NullMarked` dan NullAway di Java, tanpa `any` dan tanpa non-null assertion di TypeScript.
- Satu tanggung jawab per kelas atau modul. Abstraksi baru hanya bila ada dua pemakai nyata.
- Galat tidak pernah ditelan. Di backend dipetakan ke problem+json di satu `@RestControllerAdvice`.
- Tidak ada kode mati, impor tak terpakai, atau TODO yang tertinggal di `main`.
- Detail lengkap dan alat penjaganya ada di tabel clean code PRD bagian 11.

### Keamanan

- Query hanya dengan parameter terikat. Dilarang menyusun SQL dengan penggabungan string. Kolom urutan dari daftar putih.
- Request body selalu record DTO eksplisit, tidak pernah diikat ke entitas.
- Kepemilikan dicek di service. Akses ke data milik akun lain mengembalikan 404. Setiap endpoint dengan `{id}` punya test lintas akun.
- CSRF aktif untuk semua metode yang mengubah data, kecuali `/webhooks/whatsapp` yang dilindungi tanda tangan HMAC.
- Login utama memakai passkey (WebAuthn bawaan Spring Security). Tautan WhatsApp sekali pakai menjadi cadangan pedagang, kata sandi menjadi cadangan pendamping. Admin dan superadmin wajib passkey.
- Token: 32 byte `SecureRandom`, yang disimpan hanya hash SHA-256, dibandingkan dengan waktu konstan, sekali pakai.
- HTTP keluar hanya lewat satu `RestClient` dengan daftar putih host dan timeout (koneksi 5 detik, baca 10 detik), tidak pernah di dalam transaksi.
- Log tidak pernah memuat token, cookie, atau body berisi data pribadi. Nomor HP disamarkan (`+62812****789`).
- `{@html}` dilarang. Tidak ada token di `localStorage`.
- Unggahan maksimal 2 MB, divalidasi utuh sebelum disimpan.
- Dependensi baru harus terawat dan berlisensi jelas. `npm audit --audit-level=high` dan Dependabot wajib hijau.
- Detail lengkap ada di `SECURITY.md` (wajib dibaca sebelum menyentuh autentikasi, sesi, data pribadi, atau integrasi luar) dan PRD bagian 18.

### Performa

- Anggaran: API p95 di bawah 300 ms, pembuatan jadwal p95 di bawah 800 ms, JS awal `/p` maksimal 80 KB gzip, LCP di bawah 2,5 detik pada Slow 4G.
- Tanpa N+1 (maksimal 3 kueri per endpoint daftar), paginasi maksimal 100, tulis massal dengan `COPY` atau batch 500.
- Kunci cache selalu memuat versi model.
- MapLibre dan h3-js hanya dimuat lazy di rute yang memakai peta.
- Detail lengkap ada di PRD bagian 19.

### Bahasa dan teks

- Identifier kode dalam bahasa Inggris. Teks UI dalam bahasa Indonesia sesuai PRD bagian 9, diambil dari berkas pesan, tidak di-hardcode.
- Dilarang memakai em dash di teks apa pun: UI, pesan WhatsApp, README, dan dokumen. Pakai koma, titik dua, atau kalimat baru.
- Integrasi LLM opsional hanya dikonfigurasi lewat `LLM_BASE_URL`, `LLM_MODEL`, dan `LLM_API_KEY` (kelas `LlmProfileExtractor`), sehingga kode tidak terikat pada satu penyedia.

## Perintah

```bash
docker compose up -d db
./gradlew :api:bootRun --args='--spring.profiles.active=dev'
./gradlew check
./gradlew :api:exportOpenApi
./gradlew :api:evaluate
./gradlew :api:bundleApp
make -C data all
cd apps/app && npm run dev
cd apps/app && npm run gen:api && npm run check && npm run lint && npm run test
cd apps/app && npm run test:e2e
```

## Git

- Pesan commit memakai Gitmoji, bahasa Inggris, kalimat perintah, dan menyebut pekerjaan nyata. Contoh: `✨ add time window planner`, `🗃️ add initial PostGIS schema`, `✅ cover overnight shift edge cases`, `🔒️ verify webhook signatures`, `⚡️ cache base scores per model version`, `🐛 fix duplicate report on double tap`, `♻️ extract candidate filter from planner service`.
- Pesan commit tanpa trailer tambahan. Identitas commit memakai nama dan email pemilik repo.
- Satu milestone satu cabang (`be/b2-planner`, `fe/f2-lansia`), digabung ke `main` setelah CI hijau.
- Berkas rahasia dan hasil build tidak pernah di-commit (lihat `.gitignore`).
