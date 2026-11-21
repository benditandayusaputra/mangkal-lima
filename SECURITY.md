# Keamanan Mangkal

Dokumen ini berisi aturan keamanan yang wajib diikuti di `apps/api`, `apps/app`, `data/`, `deploy/`, dan CI. Acuannya OWASP ASVS 5.0 level 2 dan UU 27/2022 tentang Pelindungan Data Pribadi. Ringkasan ancaman dan matriks izin ada di PRD bagian 18; dokumen ini menjelaskan cara melaksanakannya. Bila aturan di sini lebih ketat daripada dokumen lain, aturan di sini yang berlaku.

## Melaporkan celah keamanan

Laporkan lewat fitur **Report a vulnerability** di tab Security repo ini. Jangan membuka issue publik untuk celah keamanan. Sertakan langkah reproduksi, dampak, dan versi atau commit yang diuji. Laporan dibalas paling lambat 3 hari kerja.

## 1. Prinsip

- **Tolak secara bawaan.** Endpoint baru tertutup sampai aturannya ditulis eksplisit di `SecurityFilterChain` dan di service.
- **Hak paling kecil.** Peran, akun basis data, container, dan token CI hanya mendapat izin yang benar-benar dipakai.
- **Berlapis.** Validasi di batas sistem, cek kepemilikan di service, dan constraint di basis data. Jangan mengandalkan satu lapisan saja.
- **Gagal tertutup.** Bila verifikasi tanda tangan, token, atau kepemilikan tidak bisa dipastikan, permintaan ditolak.
- **Data seminimal mungkin.** Data yang tidak disimpan tidak bisa bocor.

## 2. Autentikasi

### Passkey (cara masuk utama)

- Pakai dukungan bawaan Spring Security (`spring-security-webauthn`, versi 7.1 ke atas) dengan `JdbcPublicKeyCredentialUserEntityRepository` dan `JdbcUserCredentialRepository`. Dilarang menulis verifikasi WebAuthn, parsing CBOR, atau pengecekan tanda tangan sendiri.
- `rpId` adalah host dari `APP_BASE_URL`. `allowedOrigins` berisi origin produksi persis (`https://...`). `http://localhost:5173` hanya boleh ada di profil `dev`. Wildcard dilarang.
- Credential discoverable, verifikasi pengguna wajib (sidik jari, wajah, atau PIN layar), dan attestation tidak diminta.
- Nama pengguna WebAuthn adalah `app_users.id`. Email, nomor HP, dan nama asli tidak pernah dikirim ke authenticator.
- Tantangan sekali pakai, kedaluwarsa 5 menit, dan disimpan di sesi server. Ada test yang memastikan sesi JDBC bisa menyimpan objek WebAuthn.
- Mendaftarkan passkey hanya bisa dari sesi yang sudah masuk. Label passkey maksimal 40 karakter dan diperlakukan sebagai teks biasa.
- Admin dan superadmin wajib passkey. Setelah passkey pertama terdaftar, login admin dengan kata sandi ditolak (`PASSKEY_REQUIRED`). Pemulihan hanya lewat superadmin.
- Menghapus atau mencabut passkey mengakhiri semua sesi akun itu. Setiap pendaftaran, pemakaian yang gagal, dan pencabutan passkey dicatat di `audit_logs`.

### Tautan masuk WhatsApp (cadangan pedagang)

- Token 32 byte dari `SecureRandom`, dikodekan base64url. Yang disimpan hanya hash SHA-256. Token dibandingkan dengan waktu konstan, berlaku 15 menit, dan hanya bisa dipakai sekali.
- Tautan hanya dikirim ke nomor yang terdaftar. Respons permintaan tautan selalu sama, baik nomornya terdaftar maupun tidak.
- Halaman `/m/[token]` memakai `Referrer-Policy: no-referrer`. Setelah token ditukar, URL dibersihkan dengan `history.replaceState`.
- Token tidak pernah muncul di log, pesan galat, atau analitik.

### Kata sandi (cadangan pendamping)

- Hash Argon2id dengan `Argon2PasswordEncoder` (memori 19 MiB, iterasi 2, paralelisme 1, salt 16 byte, hash 32 byte).
- Panjang 10 sampai 128 karakter dan dicek terhadap daftar 10.000 kata sandi umum. Tidak ada aturan komposisi atau kedaluwarsa berkala.
- Pesan galat login generik: "Email atau kata sandi salah."

### Sesi

- Spring Session JDBC dengan cookie `MANGKAL_SESSION` (`HttpOnly`, `Secure`, `SameSite=Lax`, `Path=/`).
- ID sesi diganti setiap kali login dan setiap kali peran berubah.
- Kedaluwarsa 8 jam untuk admin dan pendamping, 30 hari untuk pedagang. Logout menghapus sesi di server, bukan hanya cookie.
- Halaman `/akun` menyediakan "keluar dari semua perangkat".

## 3. Otorisasi

- Matriks izin di PRD bagian 18 dipasang di dua tempat: aturan URL di `SecurityFilterChain` dan `@PreAuthorize` di service.
- Kepemilikan dicek di service. Data pedagang untuk pendamping selalu lewat `companion_links`. Sumber daya milik akun lain mengembalikan 404, bukan 403.
- Endpoint `/api/v1/admin/**` butuh `ADMIN` atau `SUPERADMIN`. Aksi superadmin (akun admin, reset passkey admin, parameter model) dicek lagi di service.
- Setiap endpoint dengan `{id}` punya test akses lintas akun. Setiap kelompok endpoint punya test untuk semua peran.

## 4. Validasi masukan dan keluaran

- Semua body permintaan adalah record DTO dengan Bean Validation: panjang, rentang, enum, dan format. Properti JSON yang tidak dikenal ditolak.
- Body maksimal 1 MB, kecuali unggahan GeoJSON dan CSV yang maksimal 2 MB.
- Koordinat harus berada di dalam batas wilayah layanan. Jam memakai `HH:mm` zona Jakarta. Tanggal tidak boleh lebih dari 30 hari ke belakang atau ke depan, kecuali di endpoint admin.
- GeoJSON diparse secara streaming, jumlah titik dibatasi 50.000, dan geometrinya dicek `ST_IsValid` sebelum disimpan. Bila satu fitur rusak, seluruh unggahan ditolak.
- Parameter template WhatsApp dibersihkan dari baris baru, tab, dan spasi beruntun, serta dipotong sesuai batas panjang Meta.
- Keluaran API hanya JSON. Svelte meng-escape teks secara otomatis; `{@html}` dilarang.
- SQL hanya dengan parameter terikat. Kolom urutan diambil dari daftar putih. Penggabungan string untuk SQL dilarang, termasuk di `JdbcClient`.

## 5. CSRF, CORS, dan header

- CSRF aktif lewat `CookieCsrfTokenRepository` untuk semua metode yang mengubah data, termasuk endpoint passkey. Satu-satunya pengecualian adalah `/webhooks/whatsapp`, yang dilindungi tanda tangan HMAC.
- Tidak ada CORS karena frontend disajikan dari origin yang sama. Jangan menambahkan konfigurasi CORS.
- CSP: `default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data: <host tile>; connect-src 'self' <host tile>; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'`.
- `Permissions-Policy: geolocation=(self), camera=(), microphone=(), publickey-credentials-create=(self), publickey-credentials-get=(self)`.
- `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`, dan HSTS dari Caddy (`max-age=31536000; includeSubDomains`).
- `Cache-Control: no-store` untuk `/api/v1/auth/**`, `/api/v1/me/**`, `/api/v1/companion/**`, dan `/api/v1/admin/**`.

## 6. Rahasia dan kriptografi

- Rahasia hanya dari variabel lingkungan. `.env` dan `secrets/` tidak pernah di-commit; `.env.example` berisi nama variabel tanpa nilai.
- Di VPS, berkas rahasia dimiliki root dengan izin `0600` dan tidak disimpan di repo.
- `MEDIA_SIGNING_KEY` minimal 32 byte acak. Token WhatsApp dan semua kunci diganti segera bila ada dugaan bocor.
- Algoritma yang boleh dipakai: SHA-256, HMAC-SHA256, Argon2id, dan `SecureRandom`. MD5, SHA-1, `java.util.Random`, `Math.random`, dan kriptografi buatan sendiri dilarang untuk keperluan keamanan.
- TLS 1.2 ke atas dengan sertifikat otomatis dari Caddy.

## 7. Layanan luar

- Semua HTTP keluar lewat satu bean `RestClient` dengan daftar putih host (Meta Graph API, Open-Meteo, Google TTS dan STT, dan host dari `LLM_BASE_URL` bila diisi). Timeout koneksi 5 detik, baca 10 detik, dan respons dibatasi 5 MB. Redirect ke host lain tidak diikuti.
- Webhook WhatsApp: verifikasi `X-Hub-Signature-256` atas body mentah dengan perbandingan waktu konstan sebelum apa pun, lalu idempoten berdasarkan ID pesan.
- LLM opsional hanya menerima transkrip pendaftaran tanpa nama dan nomor HP. Keluarannya divalidasi terhadap skema JSON, tidak pernah dieksekusi, dan hanya mengisi formulir yang tetap harus dikonfirmasi pedagang.

## 8. Data pribadi

- Data yang tidak disimpan: NIK, alamat lengkap, foto, koordinat mentah, dan jejak GPS. Usia hanya kelompok (`UNDER_60` atau `AGE_60_PLUS`). Lokasi kunjungan hanya sel H3.
- Persetujuan dicatat per tujuan, beserta siapa yang memberi dan kapan. Pencabutan menghapus atau menganonimkan data pribadi dalam 24 jam.
- Masa simpan mengikuti PRD bagian 12 dan dijalankan `RetentionJob`.
- Peta publik dan CSV analisis tidak memuat nama, nomor, atau posisi pedagang perorangan.
- Pendamping hanya melihat pedagang dampingannya. Admin melihat data perorangan hanya untuk moderasi dan analisis, dan aksesnya tercatat.

## 9. Log, audit, dan pemantauan

- Log berformat JSON dengan ID korelasi per permintaan. Nomor HP disamarkan (`+62812****789`). Token, cookie, kata sandi, dan body berisi data pribadi tidak pernah dicatat.
- `audit_logs` mencatat aksi admin, perubahan passkey, login gagal berturut-turut, perubahan persetujuan, penghapusan data, dan tindak lanjut analisis.
- Respons galat tanpa stack trace (`server.error.include-*` dimatikan). Actuator hanya membuka `health`.
- Lonjakan login gagal atau tanda tangan webhook yang salah ditandai di log sebagai peringatan keamanan.

## 10. Rate limit dan penyalahgunaan

- Bucket4j di memori (satu instance): login 5 per menit per IP dan 20 per jam per akun; opsi dan verifikasi passkey 10 per menit per IP; daftar 3 per jam per IP; permintaan tautan masuk 3 per jam per nomor; simulator 10 sesi per jam per IP; API umum 120 per menit per sesi.
- Laporan dan alasan dibatasi sesuai PRD (satu laporan per titik, alasan paling lambat 24 jam, bobot per minggu per sel).
- Respons `429` memakai kode `RATE_LIMITED` dan header `Retry-After`.

## 11. Dependensi dan rantai pasok

- Gradle memakai dependency locking. npm memakai `package-lock.json` yang di-commit, dan CI selalu memakai `npm ci`.
- Dependabot aktif untuk Gradle, npm, dan GitHub Actions. `npm audit --audit-level=high` wajib hijau. OWASP Dependency-Check dijalankan sebelum setiap rilis tanpa temuan tinggi.
- Dependensi baru harus dirilis dalam 12 bulan terakhir, berlisensi MIT, Apache 2.0, BSD, atau setara, dan punya alasan nyata.
- GitHub Actions dipin ke SHA commit, `permissions` bawaan `contents: read`, dan rahasia CI tidak pernah dicetak.
- gitleaks dijalankan di CI. Secret scanning dan push protection GitHub diaktifkan di pengaturan repo.

## 12. Server dan deploy

- VPS: login SSH hanya dengan kunci, login root dimatikan, firewall hanya membuka 22, 80, dan 443, fail2ban aktif, dan pembaruan keamanan otomatis menyala.
- Container berjalan sebagai pengguna non-root dengan `read_only: true` (kecuali `/data` dan `/tmp`), `cap_drop: [ALL]`, dan `no-new-privileges`.
- PostgreSQL tidak dibuka ke internet. Aplikasi memakai akun basis data sendiri yang bukan superuser.
- Cadangan `pg_dump` dienkripsi sebelum disalin ke luar VPS, dan uji pulih dilakukan minimal sekali sebelum rilis.

## 13. Pengujian keamanan

Test berikut wajib ada dan berjalan di CI:

- Matriks peran untuk setiap kelompok endpoint, dan akses lintas akun untuk setiap endpoint dengan `{id}`
- Permintaan tanpa CSRF ditolak, dan webhook dengan tanda tangan salah mengembalikan 401 tanpa efek samping
- Rate limit mengembalikan 429 di batas yang ditentukan
- Alur passkey end-to-end dengan authenticator virtual Playwright: daftar, masuk, cabut, dan admin ditolak masuk dengan kata sandi setelah punya passkey
- Tautan masuk kedaluwarsa, dipakai ulang, atau dipalsukan selalu ditolak
- Validasi unggahan GeoJSON rusak atau terlalu besar

Sebelum rilis, jalankan pemindaian ZAP baseline terhadap staging dan selesaikan temuan berisiko sedang ke atas.

## 14. Checklist review sebelum merge

- [ ] Endpoint baru punya aturan peran dan cek kepemilikan, beserta test-nya
- [ ] Body permintaan adalah DTO yang divalidasi, tanpa entitas
- [ ] Tidak ada SQL dari penggabungan string, `{@html}`, atau HTTP keluar ke host di luar daftar putih
- [ ] Tidak ada rahasia, token, atau data pribadi di kode, log, test fixture, maupun pesan galat
- [ ] Data pribadi baru tercatat tujuan, persetujuan, dan masa simpannya
- [ ] Dependensi baru memenuhi bagian 11
- [ ] Perubahan autentikasi atau sesi punya test regresi

## 15. Bila terjadi insiden

1. **Hentikan kebocoran:** cabut atau ganti token dan kunci yang terdampak, lalu hapus semua sesi di tabel Spring Session bila sesi mungkin bocor.
2. **Amankan bukti:** log, `audit_logs`, dan cadangan terakhir disalin sebelum ada perubahan.
3. **Perbaiki dan uji:** tambahkan test yang mereproduksi celahnya, lalu deploy lewat CI seperti biasa.
4. **Beri tahu:** bila data pribadi terdampak, beri tahu pedagang (lewat pendamping) dan pihak berwenang secara tertulis paling lambat 3 x 24 jam, sesuai UU 27/2022.
5. **Tulis catatan insiden:** penyebab, dampak, perbaikan, dan pencegahan.
