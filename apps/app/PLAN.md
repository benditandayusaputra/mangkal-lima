# Rencana Frontend (SvelteKit)

Jalur frontend memegang `apps/app`. Rujukan utamanya PRD bagian 8 (rute), 9 (konten), 13 (API), dan 19 (aksesibilitas, performa, PWA). Frontend tidak pernah menyentuh basis data. Semua data lewat klien API yang dihasilkan dari kontrak. Jadwal bersama dan aturan integrasi ada di `docs/plan.md`.

**Cara menandai.** Ganti `- [ ]` menjadi `- [x]` di commit yang sama dengan pekerjaannya, dan hanya bila definisi selesai di bawah terpenuhi. Tugas yang baru sebagian tetap `- [ ]`; bila perlu, pecah menjadi sub-checklist di bawahnya. Tugas non-kode dicentang oleh pemiliknya. Baris "Selesai bila" dicentang terakhir, setelah semua tugas milestone itu tercentang dan gerbangnya di `docs/plan.md` lulus.

**Definisi selesai untuk setiap tugas frontend**

- `npm run check` (svelte-check tanpa peringatan), `npm run lint`, dan `npm run test` hijau
- Setiap rute baru punya minimal satu uji Playwright dengan axe dan nol pelanggaran serius atau kritis; uji edge case diberi tag `@ec-<id>`
- Semua state ditangani: memuat, kosong, galat, dan luring
- Teks diambil dari `src/lib/i18n/id.json`, mengikuti PRD bagian 9, dan tidak memakai em dash
- Tidak ada `any`, non-null assertion, komentar di kode, atau `{@html}` dengan data dari API

## F0. Fondasi (Sabtu 21 November malam)

- [x] **F0.1 Proyek.** `npx sv create apps/app` (nama paket `mangkal-lima-app`) dengan SvelteKit 2, Svelte 5, dan TypeScript strict. `adapter-static` dengan fallback `index.html`. Halaman `/`, `/tentang-data`, dan `/privasi` di-prerender, sisanya SPA. Grup rute `(public)`, `(vendor)`, `(companion)`, `(admin)` sesuai PRD bagian 8. Fitur di `src/lib/features/` (peta, coba, pedagang, pendamping, admin) sesuai PRD bagian 11.
- [x] **F0.2 Token desain.** Tailwind dengan token warna (kontras 7:1 untuk mode lansia), skala tipografi (dasar 20 px di `/p`), jarak, dan radius di `src/lib/styles/tokens.css`, nilainya diambil dari `referensi_desain/index.html`. Memakai font sistem, tanpa unduh font (PRD bagian 19).
- [x] **F0.3 PWA.** `@vite-pwa/sveltekit` dengan manifest, ikon, halaman luring, dan strategi cache PRD bagian 19.
- [x] **F0.4 Klien API.** `npm run gen:api` menjalankan openapi-typescript dari `../../docs/api/openapi.json` ke `src/lib/api/schema.d.ts`. `src/lib/api/client.ts` memakai `openapi-fetch` dengan middleware CSRF (cookie `XSRF-TOKEN` ke header `X-XSRF-TOKEN`) dan pengubah problem+json menjadi `ApiError` berisi `code`. `src/lib/api/errors.ts` memetakan semua kode galat PRD bagian 13 ke kunci pesan di `src/lib/i18n/id.json`.
- [x] **F0.5 Mock.** MSW memakai `docs/api/examples/*.json`, aktif bila `VITE_API_MOCK=1`. Proxy Vite untuk `/api`, `/media`, `/webhooks`, `/webauthn`, dan `/login/webauthn` ke `localhost:8080`.
- [x] **F0.6 Alat mutu.** ESLint flat config (typescript-eslint strict dan eslint-plugin-svelte, melarang `any` dan non-null assertion, aturan ukuran dan kompleksitas PRD bagian 11), Prettier dengan plugin Svelte, svelte-check, Vitest, Playwright dengan `@axe-core/playwright`, dan job `app` di CI.
- [x] **F0.7 Kerangka tata letak.** Satu layout per grup rute, skip link, fokus pindah ke judul halaman setiap navigasi, dan wilayah `aria-live` untuk status.

- [x] **Selesai bila:** aplikasi jalan dengan mock, `gen:api` berhasil terhadap kontrak v0, dan semua perintah mutu hijau.

## F1. Landing dan peta publik (Minggu 22 November)

- [x] **F1.1 Landing `/`.** Masalah pedagang keliling, cara kerja dalam tiga langkah, SDG 8.3, dan tombol ke `/coba` serta `/peta`. Tanpa MapLibre dan tanpa JS berat supaya LCP aman.
- [x] **F1.2 Peta `/peta`.** MapLibre dan h3-js dimuat dengan dynamic import hanya di rute ini. Heat layer dibangun dari ID sel hex dengan `cellToBoundary`, kontrol jenis dagangan, jam, dan jenis hari, legenda, serta panel detail sel yang memakai endpoint penjelasan.
- [x] **F1.3 Alternatif teks peta.** Tabel 10 sel teratas untuk pembaca layar, dan semua kontrol bisa dipakai dengan keyboard.
- [x] **F1.4 Atribusi.** Atribusi OSM dan sumber tile dari `TILE_STYLE_URL` tampil di peta.
- [x] **F1.5 Landing bergambar.** Tujuh ilustrasi SVG statis di `static/ilustrasi/` bergaya logo (garis hijau tua, oranye, putih), dengan figur manusia dari Open Peeps (CC0) yang garisnya diwarnai ulang. Animasinya ringan dan mati saat pengguna memilih kurangi gerakan. Bagian masalah, pratinjau peta peluang laku, linimasa uji lapangan, dan ajakan penutup ditambahkan. Tipografi memakai skala `text-display`, `text-heading`, `text-title`, dan `text-lead` di token, dan tiap bagian muncul pelan saat di-scroll (mati saat kurangi gerakan).
- [x] **F1.6 Tema terang dan gelap (FR-60).** Token warna diganti lewat `data-theme` di `<html>`; `static/theme.js` memasang tema sebelum halaman tampil (mengikuti sistem bila belum ada pilihan); tombol di header publik menyimpan pilihan di `localStorage`; logo punya versi terang untuk latar gelap; ilustrasi tampil di atas panel terang; kontras tema gelap dicek dengan axe di `/` dan `/p`.

- [ ] **Selesai bila:** `/peta` memakai API asli (G1), bundle landing tidak memuat MapLibre, dan Lighthouse landing memenuhi anggaran PRD bagian 19.

## F2. Mode lansia `/p` (Senin 23 November malam)

- [ ] **F2.1 `/p` jadwal hari ini.** Kartu besar per titik (jam, nama tempat, jarak, alasan singkat), teks 20 px, tombol 56 px, kontras 7:1, dan maksimal 3 tombol per layar: Dengarkan, Libur, Habis.
  - [x] Kartu besar titik sekarang atau berikutnya (jam, nama tempat, alasan singkat, label keyakinan), teks 20 px, tombol 56 px, Buka di Maps, Dengarkan, Libur atau Habis
  - [ ] Jarak ke titik: belum ada di kontrak `PlanStopView`. Perlu field jarak dari API atau dihitung dari geolokasi HP
- [x] **F2.2 Laporan per titik.** Tombol Ramai, Biasa, dan Sepi muncul setelah jam titik itu lewat, lalu terkunci setelah terkirim.
- [x] **F2.3 `/p/jadwal` dan `/p/atur`.** Seluruh jadwal hari ini termasuk rute cadangan, serta pengaturan jam kerja, jenis dagangan, kendaraan, dan lokasi rumah lewat tombol "pakai lokasi sekarang", tanpa peta interaktif karena pin cukup dibuka di aplikasi peta bawaan HP (PRD bagian 19).
- [x] **F2.4 Luring.** Jadwal terakhir disimpan untuk dibaca saat luring. Antrean laporan di IndexedDB dikirim ulang saat event `online`, idempoten per `planStopId` (EC-25).
- [x] **F2.5 Semua state.** Belum ada jadwal (sebelum 04.30), jadwal dibatalkan karena `NO_FEASIBLE_PLAN`, Libur, Habis, galat jaringan, dan sesi habis.
- [x] **F2.6 Alasan Sepi.** Setelah Sepi, layar alasan sesuai microcopy PRD bagian 9: tiga tombol, lalu layar "Alasan lain" dengan tiga tombol berikutnya, dan tombol lewati. Alasan ikut antrean luring yang sama dengan laporan (EC-25).
- [x] **F2.7 `/p/riwayat`.** 14 hari terakhir, satu kartu per hari: tempat, hasil (ikon dan kata, bukan warna saja), alasan, dan hasil harian. Tombol "Saya jualan di sini" meminta lokasi hanya saat ditekan. Pertanyaan hasil akhir hari tampil bila hari itu belum diisi.

**Catatan integrasi API F2** (semua bagian F2 saat ini memakai mock MSW dari `docs/api/examples/me-*.json`; cek satu per satu saat backend dan `contract-v1` siap):

- [x] `GET /api/v1/me/plan` sebelum 04.30: backend mengembalikan `404 NOT_FOUND` (juga untuk hari libur kerja), sama dengan anggapan frontend
- [x] Jadwal `NO_FEASIBLE_PLAN`: backend menyimpan jadwal `CANCELLED` dengan `changeReason` `NO_FEASIBLE_PLAN` dan mengembalikannya sebagai `PlanView` biasa
- [x] `PlanStopView.reportId` terisi setelah laporan dan ikut ke versi jadwal berikutnya
- [x] Laporan ganda tidak galat: backend mengembalikan `201` dengan laporan yang sudah ada. `409 CONFLICT` hanya untuk laporan sebelum titik mulai, alasan setelah 24 jam `409 REASON_WINDOW_CLOSED`; antrean luring membuang keduanya
- [x] Field nullable dikirim `null` (tanpa aturan inclusion di Jackson); frontend memakai `?? undefined` dan cek truthy di semua tempat, jadi `null` dan absen sama-sama aman
- [ ] `GET /api/v1/me/plan/audio`: URL `/media/audio/{id}.ogg?exp=&sig=` berlaku 1 jam. Regex service worker sekarang ikut menyimpan `/me/plan/audio` (network-first) supaya audio cache-first bisa diputar luring. Belum diuji dengan audio nyata karena TTS produksi belum dikonfigurasi
- [x] Penjaga sesi grup `(vendor)` di `+layout.ts` (F4.3): `UNAUTHENTICATED` saat ini hanya menampilkan pesan sesi habis, belum mengarahkan ke `/masuk`
- [x] Sapaan memakai `displayName` dari `GET /api/v1/auth/me`, yang untuk pedagang berisi nama panggilan
- [x] Alasan `DILARANG_ATAU_PUNGUTAN` cukup disimpan sebagai alasan; alur FR-39 dan `POST /api/v1/me/flags` dihapus dari PRD
- [x] Riwayat: `GET /api/v1/me/history` memuat hari ini, termasuk hari yang hanya punya hasil akhir
- [x] Passkey di `/p/atur` (F4.5) dan pengosongan IndexedDB saat logout (`clearOfflineData`, F4)
- [x] Rute cadangan: backend (dan PRD bagian 13) hanya mengirim `backupFirstStop` (label dan koordinat), bukan titik BACKUP di `stops`. `/p/jadwal`, `/coba`, dan `/pendamping/[id]` menampilkan titik pertama cadangan, dan contoh di `docs/api/examples` disesuaikan
- Keterangan: mock MSW menggeser semua tanggal contoh dari 25 November ke hari ini supaya demo selalu tampil sebagai jadwal hari ini. Hanya berlaku saat `VITE_API_MOCK=1`

- [ ] **Selesai bila:** semua bagian jalan dengan mock, lalu pindah ke API asli setelah `contract-v1` tanpa mengubah komponen; axe nol pelanggaran serius; bisa dipakai penuh dengan keyboard dan pembaca layar.

## F3. Simulator `/coba` (Selasa 24 November malam)

- [x] **F3.1 Tampilan percakapan.** Gelembung pesan dengan gaya netral milik Mangkal, tanpa logo, warna, atau elemen merek WhatsApp. Template dengan header lokasi tampil sebagai kartu peta kecil, tombol balasan maksimal 3, dan pemutar audio untuk Dengarkan.
- [x] **F3.2 Kendali simulasi.** Pilih persona (Pak Darto, Bu Narti, Mas Rian), tombol majukan jam ke kejadian berikutnya, dan tombol mulai ulang. Label "Simulasi" selalu terlihat.
- [x] **F3.3 Panel peta.** Rute utama dan cadangan beserta titiknya, memakai komponen peta F1 yang dimuat lazy, plus penjelasan "mengapa titik ini".
- [x] **F3.4 Batas dan akhir hari.** Pesan ramah untuk `RATE_LIMITED` (EC-23) dan ringkasan hari ketika jam simulasi melewati semua titik (EC-24).

- [ ] **Selesai bila:** satu hari simulasi penuh berjalan terhadap backend asli (G3) dan uji `@smoke` untuk `/coba` lulus.

**Catatan integrasi API F3** (`/coba` saat ini memakai mesin tiruan `src/lib/mocks/sim-engine.ts` lewat MSW dan Playwright; cek satu per satu saat backend B3 siap):

- [ ] Panel rute mengambil jadwal lewat `POST /sim/sessions/{id}/web-login` lalu `GET /me/plan?date=` dengan tanggal dari `simClock`, karena jadwal simulator dibuat untuk besok. Membuka `/coba` tetap menimpa sesi masuk yang sudah ada di browser itu; usulan backend: `GET /sim/sessions/{id}/plan`, atau sertakan rencana di `SimTurn`.
- [x] Jam di tombol "Majukan jam" memakai aturan yang sama dengan `SimClockPlanner`: pengingat 15 menit sebelum titik berikutnya, jam titik selesai, lalu penutup hari 30 menit setelah titik terakhir.
- [ ] Sesi dimulai pukul 04.30 (`simClock` awal) sebagai pengganti tombol "04.30 buat jadwal" di PRD bagian 8; kontrak hanya punya `MORNING`, `NEXT_MOVE`, `STOP_END`.
- [x] `dayFinished` di backend benar setelah jam melewati akhir titik terakhir + 30 menit (saat pertanyaan hasil harian dikirim), atau bila tidak ada jadwal aktif (Libur, Habis, Dibatalkan). Tombol "Selesai titik" tetap aktif sampai saat itu.
- [x] `RATE_LIMITED` (10 sesi per IP per jam) dari `POST /sim/sessions` tampil sebagai pesan EC-23; `Retry-After` belum dipakai.
- [ ] Token simulator hanya disimpan di memori (aturan tanpa token di storage), jadi muat ulang halaman memulai sesi baru. Transkrip `GET /sim/sessions/{id}` (API-43) belum dipakai.
- [ ] Pesan suara memakai `url` dari pesan `AUDIO`; di mock `/media/demo/jadwal.ogg` belum ada sehingga tampil "Suara belum bisa diputar".
- [x] `VOICE_SAMPLE` dikirim tanpa `payload`. Backend tidak memilih contoh suara per persona: bila baru ditanya alasan, dicatat `LAINNYA`, bila tidak, dibalas tombol bantuan.
- [x] CSRF aktif untuk `/api/v1/sim/**` dan semua POST login. Halaman statis tidak memanggil API sebelum POST pertama, jadi klien sekarang mengambil cookie `XSRF-TOKEN` lewat `GET /api/v1/auth/me` bila cookie belum ada (`withFreshCsrfHeader`), juga untuk passkey.
- [ ] Mock memakai rute Pak Darto (`me-plan.json`) untuk ketiga persona, dengan teks pesan dari PRD bagian 9; backend membuat jadwal dan teks sesuai persona.

## F4. Masuk, daftar, pendamping (Rabu 25 November malam)

- [x] **F4.1 `/masuk` dan `/daftar`.** Tombol utama "Masuk dengan sidik jari" (passkey). Cadangannya: pedagang meminta tautan masuk lewat WhatsApp, pendamping masuk dengan email dan kata sandi. Admin hanya bisa memakai passkey setelah passkey pertamanya terdaftar. Pesan galat tidak membocorkan apakah sebuah akun ada.
- [x] **F4.2 `/m/[token]`.** Menukar token menjadi sesi, menawarkan passkey sekali bila HP mendukung, lalu mengarahkan ke `/p`. Halaman `LINK_EXPIRED` menawarkan tautan baru (EC-18).
- [x] **F4.3 Penjaga rute.** `+layout.ts` per grup memanggil endpoint profil sesi, lalu mengarahkan sesuai peran.
- [x] **F4.4 Pendamping.** `/pendamping` (daftar pedagang dampingan), `/pendamping/baru` (pendaftaran berbantuan dengan persetujuan eksplisit dan teks UU PDP), `/pendamping/[id]` (jadwal, laporan, riwayat kunjungan 30 hari, kirim ulang tautan masuk, cabut passkey bila HP hilang).
- [x] **F4.5 Passkey.** `src/lib/auth/passkey.ts` memakai `@simplewebauthn/browser`: ambil opsi dari `/webauthn/register/options` atau `/webauthn/authenticate/options`, jalankan `startRegistration` atau `startAuthentication`, kirim hasilnya ke `/webauthn/register` (dibungkus `{ publicKey: { credential, label } }`) atau `/login/webauthn`, selalu dengan header CSRF. Tombol hanya tampil bila `PublicKeyCredential` ada dan `isUserVerifyingPlatformAuthenticatorAvailable()` bernilai benar. Kelola passkey di `/p/atur` dan `/akun`. Galat dan pembatalan memakai microcopy PRD bagian 9 (EC-31, EC-35, EC-36).

- [ ] **Selesai bila:** tautan masuk dari WhatsApp membuka `/p` (G4) dan pendamping bisa mendaftarkan pedagang pilot dari ponsel, dan pedagang pilot bisa masuk lagi dengan sidik jari tanpa tautan baru.

**Catatan integrasi API F4** (semua bagian F4 memakai mock: `docs/api/examples/auth-*.json` dan `companion-*.json` lewat MSW, sesi tiruan di `src/lib/mocks/auth-handlers.ts`, dan passkey diuji dengan authenticator virtual Chromium di Playwright; cek satu per satu saat backend B4 siap):

- [ ] Kontrak belum punya endpoint bagi pedagang untuk meminta tautan masuk dari website (PRD bagian 8 dan batas "3 per jam per nomor" di bagian keamanan). Saat ini "Kirim tautan ke WhatsApp" di `/masuk` hanya menjelaskan cara membuka tautan dari pesan Mangkal atau meminta pendamping. Usulan backend: `POST /api/v1/auth/link/request` dengan nomor WhatsApp, selalu `202` supaya tidak membocorkan nomor terdaftar.
- [x] Endpoint WebAuthn bawaan Spring Security 7.1 cocok dengan `passkey.ts` (path, metode, `{ publicKey: { credential, label } }`, CSRF). `rpId` diambil dari host `APP_BASE_URL`; profil `dev` mengizinkan `http://localhost:5173`.
- [ ] Mode mock (`VITE_API_MOCK=1`) tidak meniru WebAuthn, sehingga tombol sidik jari di browser dev akan gagal; alurnya hanya teruji di Playwright.
- [x] Token bekas, kedaluwarsa, salah, atau milik akun nonaktif mengembalikan `410 LINK_EXPIRED`; format token salah `422 VALIDATION_FAILED`.
- [x] Galat login `UNAUTHENTICATED` dan `VALIDATION_FAILED` ditampilkan dengan satu pesan yang sama; daftar `CONFLICT` memakai pesan umum, dan kata sandi umum (galat field `password`) punya pesan sendiri.
- [ ] Admin dengan `passkeyRequired` dan belum punya passkey diarahkan ke `/akun` setelah masuk; `PASSKEY_REQUIRED` saat login kata sandi tampil sebagai pesan.
- [x] Penjaga rute memanggil `GET /auth/me` di setiap grup; tamu mendapat `401 UNAUTHENTICATED` (dicek di produksi), galat jaringan tidak memblokir.
- [ ] `/pendamping` memuat satu halaman berisi 100 pedagang (`size=100`), belum ada paginasi.
- [ ] `/pendamping/[id]` menampilkan jadwal hari ini dan sekarang bisa mencabut persetujuan (`DELETE`, FR-05, `202`). Tab Besok menampilkan perkiraan jadwal besok dari `GET /plan/preview`, dimuat saat tab dibuka.
- [x] `/pendamping/[id]/ubah` mengubah data dan pengaturan pedagang (`PATCH`). Mengosongkan nomor WhatsApp menghapusnya (`removeWaPhone`), dan persetujuan WhatsApp bisa diberi atau dicabut (`consentWhatsapp`).
- [x] QR dari `LoginLinkView.qrSvg` berupa teks `<svg>` mentah dan ditampilkan sebagai `<img>` data URI (tanpa `{@html}`); CSP `img-src` mengizinkan `data:`.
- [ ] `/akun`: ganti kata sandi dan "keluar dari semua perangkat" belum ada endpoint-nya di kontrak; yang tersedia hanya keluar dari perangkat ini.
- [x] Nomor WhatsApp dinormalkan di frontend ke format `+62`; pola backend `^\+[1-9]\d{7,14}$` sama dengan frontend. Jam kerja minimal 60 menit juga dicek di form pendamping seperti di backend.

## F5. Admin, tentang data, privasi (Kamis 26 November malam)

- [x] **F5.2 `/admin/titik`, `/admin/acara`, `/admin/laporan`.** Tabel dengan paginasi server, formulir tambah dan ubah, dan moderasi laporan yang ditandai.
- [x] **F5.3 `/admin` dan `/admin/evaluasi`.** Ringkasan (pedagang aktif, laporan hari ini, status job) dan riwayat evaluasi M1 dan M2 dalam bentuk tabel serta grafik sederhana.
- [x] **F5.4 `/tentang-data` dan `/privasi`.** Sumber data dan atribusinya, metode skor dalam bahasa awam, batasan, serta kebijakan privasi sesuai UU PDP. Keduanya di-prerender.
- [x] **F5.5 `/admin/analisis`.** Filter minggu, wilayah, dagangan, dan jam; kartu ringkasan (M13 sampai M15); grafik kalibrasi per desil skor beserta tabel angkanya; tabel titik meleset dengan alasan terbanyak dan tombol tindak lanjut (turunkan prioritas, tandai saingan, abaikan); tombol buat snapshot dan unduh CSV. Semua tabel memakai paginasi server.

- [ ] **Selesai bila:** admin menambah acara dan jadwal hari ini di sekitarnya dibuat ulang (smoke test nomor 5), dan `/admin/analisis` menampilkan titik meleset dari data uji.

**Catatan integrasi API F5** (semua halaman admin memakai mock dari `docs/api/examples/admin-*.json`; di mode `VITE_API_MOCK=1` masuk sebagai admin dengan email yang diawali `admin`; cek satu per satu saat backend B5 siap):

- [ ] Kontrak belum punya daftar riwayat evaluasi (`GET /admin/evaluation/runs`). `/admin/evaluasi` hanya menampilkan hasil run di sesi itu, sedangkan M1 dan M2 terakhir tampil dari `GET /admin/metrics` di `/admin`. Grafik riwayat M1 dan M2 menunggu endpoint itu.
- [x] Nama metrik dari backend: `M1`, `M1_RANDOM`, `M1_POI_DENSITY`, `M2`, `M2_POI_DENSITY`, dan `INTERVIEWS` (jumlah, tidak ikut skala grafik). Evaluasi tanpa data wawancara (`422`) menampilkan pesan sendiri.
- [x] `GET /admin/analysis` memakai `from`, `to`, `product`, dan `area` (teks bebas, maksimal 80); memang tidak ada parameter jam.
- [ ] `missedStops`, `calibration`, dan `reasons` di `AnalysisView` berupa daftar penuh tanpa paginasi; tabel tindak lanjut dan snapshot memakai paginasi server.
- [x] `m13` (bisa negatif), `m14`, dan `m15` dikirim sebagai pecahan 0 sampai 1 dan ditampilkan sebagai persen.
- [ ] Tindak lanjut dikirim dengan `product` dari filter dagangan (kosong berarti semua). Label titik di tabel tindak lanjut diambil dari titik meleset minggu yang sedang dibuka; di luar itu tampil ID titik.
- [x] Unduh CSV memakai tautan langsung dengan atribut `download`; backend mengirim `text/csv` tanpa `Content-Disposition`, jadi nama berkasnya `{id}.csv`.
- [ ] Lokasi titik, titik mitra, dan acara diisi sebagai lintang dan bujur, belum dengan pemilih peta.
- [x] `PartnerView` memuat `capacity` dan `sheltered`, dan formulir ubah titik mitra mengisinya dari data tersimpan.
- [x] Waktu acara dikirim sebagai waktu Jakarta (`+07:00`) dari `datetime-local` dan diterima sebagai `OffsetDateTime`.
- [x] Unggah CSV wawancara memakai field `file` dan header CSRF; batas multipart Spring dinaikkan ke 2 MB supaya sama dengan cek di browser.
- [x] Kelola akun admin di `/admin/akun` (hanya superadmin, menu tersembunyi untuk admin biasa): tambah akun, nonaktifkan atau aktifkan, reset sidik jari, dan hapus. Menghapus admin yang pernah membuat acara atau tindak lanjut bisa gagal karena foreign key; nonaktifkan dulu.
- [x] Tombol "Jalankan pekerjaan sekarang" di `/admin` memanggil `POST /api/v1/admin/jobs/{job}` untuk skor dasar, jadwal hari ini, cuaca, dan kualitas laporan. Nama job di tabel status (`BASE_SCORE`, `DAILY_PLAN`, `WEATHER`, `OUTBOX`) diberi label.

## F6. Aksesibilitas, performa, uji lansia (Jumat 27 November malam)

Fitur dibekukan sejak awal malam. Mulai saat ini yang boleh masuk hanya perbaikan.

- [ ] **F6.1 Aksesibilitas.** Playwright dengan axe di semua rute, cek manual dengan keyboard dan VoiceOver atau TalkBack di `/p`, `/coba`, dan `/masuk`, `prefers-reduced-motion` dihormati, dan alur passkey diuji dengan authenticator virtual Playwright di Chromium.
  - [x] Axe di semua rute: tema terang per rute, tema gelap lewat `tests/a11y.e2e.ts`, termasuk halaman 404 (sekarang punya `<title>`)
  - [x] Alur keyboard otomatis: masuk pendamping, lapor titik, peta, skip link, fokus judul setiap navigasi
  - [x] `prefers-reduced-motion`: animasi muncul dan shimmer skeleton mati (diuji)
  - [x] Passkey dengan authenticator virtual Chromium (F4)
  - [ ] Cek manual VoiceOver atau TalkBack di `/p`, `/coba`, dan `/masuk` di HP asli
- [ ] **F6.2 Performa.** Lighthouse CI dengan ambang PRD bagian 3 (performa 85, aksesibilitas 95). Cek ukuran bundle: JS `/p` maksimal 80 KB gzip, MapLibre hanya di rute peta. LCP di bawah 2,5 detik pada Slow 4G.
  - [x] `tests/bundle.e2e.ts`: JS awal `/p` 73,9 KB gzip (batas 80 KB); MapLibre dan h3-js tidak termuat statis di rute mana pun
  - [x] Lighthouse CI (`npm run lighthouse`, `lighthouserc.json`, job `app` di CI): performa minimal 0,85, aksesibilitas minimal 0,95, dan CLS maksimal 0,1 sebagai gerbang; terakhir performa 0,93 sampai 0,99 dan aksesibilitas 1 untuk `/`, `/p`, `/peta`
  - [ ] LCP Slow 4G di bawah 2,5 detik untuk `/p`: median simulasi 2,4 sampai 2,7 detik (berfluktuasi di sekitar batas), `/` 2,2 sampai 2,3 detik, `/peta` 2,2 sampai 2,6 detik. LCP dicek sebagai peringatan di Lighthouse CI
- [ ] **F6.3 Uji kegunaan lansia.** Hasil pilot Rabu sampai Jumat dirangkum. Tiga masalah teratas dari pedagang 60 tahun ke atas diperbaiki malam ini.
  - [x] Protokol dan tabel hasil di `docs/uji-lansia.md`
  - [ ] Hasil pilot diisi dan tiga masalah teratas diperbaiki (butuh data lapangan)
- [x] **F6.4 Konten.** Cocokkan semua teks dengan PRD bagian 9, pastikan tidak ada em dash, dan semua pesan galat bisa dipahami tanpa istilah teknis.

- [ ] **Selesai bila:** semua uji hijau, angka Lighthouse dan anggaran bundle terpenuhi, dan hasil uji lansia tercatat untuk proposal.

**Catatan F6**

- [ ] **CSP produksi memblokir aplikasi.** `index.html` dan `200.html` hasil SvelteKit selalu memuat satu skrip bootstrap inline, sedangkan header CSP backend `script-src 'self'` tanpa hash. Di produksi browser akan menolak skrip itu dan aplikasi tidak jalan. Perlu keputusan backend (B6.1): hitung hash SHA-256 skrip inline dari berkas HTML yang dibundel saat aplikasi Spring mulai lalu tambahkan ke `script-src`, atau pakai `kit.csp` dengan mode `hash` lalu sesuaikan header. Uji e2e tidak menangkap ini karena `vite preview` tidak mengirim CSP.
- Perbaikan performa yang sudah masuk: logo WebP 2x (64 KB dan 48 KB menjadi sekitar 9 KB), favicon dan ikon PWA dikecilkan, pengecekan peran di `(vendor)` tidak lagi menahan render dan tidak memanggil `/auth/me` dua kali, jadwal diambil paralel dengan antrean laporan, dan `static/theme.js` mem-preload `/api/v1/auth/me` serta `/api/v1/me/plan` hanya di `/p` supaya request API berangkat bersamaan dengan JS (diuji di `tests/plan-preload.e2e.ts`).
- Sisa LCP `/p` pada kunjungan pertama adalah boot JS (FCP simulasi sekitar 1,9 detik dengan CPU diperlambat 4 kali). Kunjungan berikutnya memakai cache service worker. Langkah lanjut bila perlu: pecah `id.json` per area (sekitar 12 KB gzip ikut dimuat di `/p`), dan tampilkan jadwal tersimpan dari IndexedDB sambil menunggu jadwal baru.
- `theme.js` sengaja tetap sinkron di `<head>` supaya tema tidak berkedip; biayanya satu request kecil yang menahan render.
- Lighthouse lokal dan CI berjalan tanpa backend, jadi request API mendapat galat dan `/p` menampilkan keadaan tanpa jadwal. Angka dengan backend asli perlu diukur ulang di staging.

## F7. Submit (Sabtu 28 November pagi)

- [ ] Pastikan build final ikut di dalam JAR lewat `./gradlew :api:bundleApp` dan smoke test produksi hijau.
- [ ] Ambil tangkapan layar untuk proposal dan rekam alur `/coba`, `/p`, dan `/peta` untuk video.
- [ ] Buka URL produksi dari ponsel lain yang belum pernah memakai aplikasi untuk memastikan PWA dan halaman publik bisa diakses.
