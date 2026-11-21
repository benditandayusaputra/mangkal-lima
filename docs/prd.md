# Mangkal: PRD dan Spesifikasi Teknis

Nov 21, 2026 · @Bendi Tandayu Saputra

## 1. Ringkasan, tujuan, dan non-tujuan

Mangkal adalah website PWA yang memberi pedagang keliling jadwal dan titik singgah per jam setiap hari, dikirim lewat WhatsApp atau dibuka di mode lansia. Mangkal hanya menyarankan titik yang legal, lalu belajar dari laporan Ramai, Biasa, atau Sepi. Karya ini untuk SEVENT X Software Development kategori Website, subtema SDG 8 (target 8.3, usaha mikro dan sektor informal), dengan target kirim **Sabtu 28 November 2026 pagi**.

| Aspek | Keputusan |
| --- | --- |
| Backend | Spring Boot 4.1 dengan Java 21, satu aplikasi (modular monolith) |
| Frontend | SvelteKit 2, Svelte 5 runes, TypeScript, Tailwind; dibangun sebagai SPA statis dan disajikan oleh Spring Boot dari domain yang sama |
| Basis data | PostgreSQL 16 dengan PostGIS, satu-satunya penyimpanan data (sesi login, antrean pekerjaan, dan cache juga di PostgreSQL) |
| Routing | GraphHopper (embedded) di atas data OSM Jakarta |
| Wilayah MVP | Jakarta Selatan, 6 jenis dagangan |
| Dasar riset | Dokumen riset tim (wawancara, data terbuka, dan pemetaan pesaing). Bila dokumen ini berbeda dengan riset, dokumen ini yang berlaku |

Spring Boot 4.1.0 adalah rilis stabil terbaru sejak 10 Juni 2026, dan cabang 3.5 sudah tidak didukung open source sejak 30 Juni 2026 ([HeroDevs](https://www.herodevs.com/blog-posts/spring-boot-versions-eol-dates-and-latest-releases-april-2026)). Jadi proyek dimulai di 4.1.x.

**Tujuan**

| ID | Tujuan | Ukuran |
| --- | --- | --- |
| G1 | Pedagang tahu harus ke mana dan jam berapa tanpa mengetik | Jadwal pagi terkirim sebelum 05.15; tiga ketukan cukup untuk semua aksi harian |
| G2 | Rekomendasi tidak pernah menjerumuskan ke penertiban | Nol pin di trotoar, badan jalan arteri, halte, atau koridor penertiban (uji otomatis) |
| G3 | Rekomendasi lebih baik dari tebakan | Hit rate 3 teratas di atas pembanding acak pada data wawancara lapangan |
| G4 | Juri bisa mencoba seluruh alur dari browser | Simulator WhatsApp dan mode lansia berjalan tanpa nomor terdaftar |
| G5 | Pedagang lansia bisa memakai sendiri | Uji kegunaan 5 lansia: semua menyelesaikan tugas lapor |

**Non-tujuan**

- Tidak melacak posisi pedagang secara langsung dan tidak menampilkan lokasi pedagang perorangan ke publik.
- Tidak menyarankan berdagang di trotoar, badan jalan, jembatan penyeberangan, atau halte.
- Tidak memproses CCTV atau citra jalan pada rilis lomba.
- Tidak menjadi marketplace pembeli atau aplikasi pemesanan.
- Tidak membuat aplikasi mobile native; PWA sudah cukup.
- Tidak menjual data individu kepada siapa pun, termasuk penegak ketertiban.

## 2. Pengguna, persona, dan peran sistem

Pengguna utama adalah pedagang keliling makanan dan minuman; lansia menjadi patokan desain. Pendamping keluarga adalah bagian inti alur, karena lansia banyak bergantung pada orang lain saat memakai teknologi.

| Persona | Situasi | Yang dibutuhkan dari Mangkal |
| --- | --- | --- |
| Pak Darto, 67, jual kopi dengan sepeda di Tebet | Tidak bisa mengetik di HP, terbiasa voice note dan panggilan WhatsApp; pindah 1 sampai 2 kali sehari | Satu pesan pagi berisi suara dan pin; tombol lapor; tidak ada formulir |
| Mas Rian, 28, jual kopi dengan motor | Pindah 3 sampai 4 kali sehari; sering bertemu pedagang kopi lain di titik yang sama | Rute per jam, titik yang tidak penuh pesaing sejenis |
| Bu Narti, 61, jual jajanan pakai gerobak | Jarang jauh dari rumah; takut kena penertiban | Jam terbaik dan dua atau tiga titik aman dekat rumah |
| Sari, 30, anak Pak Darto | Mengurus HP bapaknya dari jauh | Mendaftarkan bapaknya, melihat jadwal, mengubah jam kerja |
| Admin wilayah | Operator Mangkal atau mitra kelurahan | Mengelola zona larangan, koridor penertiban, acara, titik mitra, dan memeriksa laporan |
| Juri atau tamu | Membuka link karya dari laptop | Mencoba alur pedagang lewat simulator tanpa mendaftar |

**Peran di sistem**

| Peran | Cara masuk | Hak utama |
| --- | --- | --- |
| `GUEST` | Tanpa login | Landing, peta panas agregat, simulator dengan pedagang demo, halaman data dan privasi |
| `VENDOR` | Tautan sekali pakai dari WhatsApp atau dari pendamping | Melihat jadwal sendiri, mendengarkan, melapor, libur, dagangan habis, mengubah jam kerja |
| `COMPANION` | Email dan kata sandi | Mendaftarkan dan mengelola pedagang yang ia dampingi, dengan persetujuan pedagang |
| `ADMIN` | Email dan kata sandi | Zona, koridor, acara, titik singgah, titik mitra, moderasi laporan, membuat ulang jadwal |
| `SUPERADMIN` | Email dan kata sandi | Semua hak admin, kelola akun admin, parameter model |

Satu pedagang boleh punya lebih dari satu pendamping, dan satu pendamping boleh mendampingi beberapa pedagang. Pedagang tanpa HP tetap bisa dilayani: jadwalnya dikirim ke nomor pendamping.

## 3. Metrik keberhasilan

Metrik produk diukur dari wawancara lapangan 22 November dan uji coba 25 sampai 27 November; metrik teknis diukur otomatis di CI dan di server produksi. Semua angka ditulis apa adanya di proposal, termasuk yang meleset.

| ID | Metrik | Target | Cara ukur |
| --- | --- | --- | --- |
| M1 | Hit rate 3 teratas | Lebih tinggi dari pembanding sel acak dan pembanding kepadatan POI saja | `./gradlew :api:evaluate` atas `data/eval/interviews.csv` |
| M2 | Korelasi Spearman skor dengan label Ramai, Biasa, Sepi | Positif | Skrip evaluasi yang sama |
| M3 | Pin di ruang terlarang | 0 | Uji otomatis atas 1.000 jadwal acak di wilayah demo |
| M4 | Selisih waktu tempuh rute | Di bawah 20% pada 10 rute contoh | Dibandingkan dengan pengukuran lapangan atau Google Maps |
| M5 | Keterlibatan uji coba | Dilaporkan apa adanya | Persentase jadwal pagi yang dibalas minimal satu tombol |
| M6 | Kegunaan mode lansia | 5 dari 5 menyelesaikan tugas lapor; SUS dilaporkan | Uji ISO 9241-11 dengan lima pengguna |
| M7 | Waktu buat jadwal satu pedagang | p95 di bawah 800 ms | Log `plan.generate.duration` |
| M8 | Waktu respons API baca | p95 di bawah 300 ms | Micrometer di produksi |
| M9 | Lighthouse mobile halaman `/p` dan `/peta` | Performance 85+, Accessibility 95+ | CI dengan Lighthouse |
| M10 | Pelanggaran axe serius atau kritis | 0 | Playwright dengan axe di semua rute |
| M11 | Ketersediaan link karya | 99% selama penilaian 1 sampai 4 Desember | Monitor uptime tiap 5 menit |
| M12 | Kemudahan masuk | Persentase pedagang pilot yang memakai passkey dan waktu masuk median dilaporkan apa adanya; target masuk dengan passkey di bawah 10 detik | Log autentikasi (metode dan durasi) dan uji kegunaan |
| M13 | Akurasi rekomendasi di lapangan | Titik berskor tinggi (persentil 70 ke atas) lebih sering dilaporkan Ramai atau Biasa daripada titik berskor rendah; dilaporkan apa adanya | `AnalysisJob` dan `/admin/analisis` |
| M14 | Tingkat kunjungan | Persentase titik jadwal yang benar-benar didatangi, beserta alasan titik yang tidak didatangi; dilaporkan apa adanya | Tabel `stop_visits` |
| M15 | Hasil harian pedagang | Sebaran Lebih laku, Sama saja, dan Kurang laku selama pilot; dilaporkan apa adanya | Tabel `day_outcomes` |

## 4. Ruang lingkup rilis

Yang wajib adalah semua yang dibutuhkan agar juri bisa menjalankan alur pedagang penuh dari browser dan agar klaim di proposal punya bukti. Sisanya hanya dikerjakan bila yang wajib sudah lulus uji.

| Prioritas | Isi | Kebutuhan fungsional |
| --- | --- | --- |
| Wajib | Akun pendamping dan admin, pendaftaran pedagang oleh pendamping, tautan masuk pedagang, login passkey untuk semua peran | FR-01 sampai FR-05, FR-48 sampai FR-51 |
| Wajib | Grid H3, skor dasar, cuaca, acara, zona larangan sebagai filter, titik singgah legal, penjelasan dan label kepercayaan | FR-06 sampai FR-12 |
| Wajib | Jadwal harian, rute utama dan cadangan, jangkauan per kendaraan, buat ulang jadwal | FR-13 sampai FR-16 |
| Wajib | WhatsApp: template pagi, pengingat, tombol laporan, pesan suara, webhook, outbox, batas pesan | FR-18 sampai FR-21, FR-23 sampai FR-25 |
| Wajib | Mode lansia di website, PWA luring | FR-26 sampai FR-31 |
| Wajib | Simulator WhatsApp, peta panas, penjelasan sel, halaman data dan atribusi | FR-32 sampai FR-35 |
| Wajib | Laporan relatif, pembaruan empirical Bayes, anti-laporan palsu, laporan titik bertuan, alasan laporan, riwayat kunjungan | FR-36 sampai FR-39, FR-52 sampai FR-55 |
| Wajib | Panel admin, alat evaluasi, laporan analisis rekomendasi | FR-40 sampai FR-45, FR-47, FR-57, FR-59 |
| Sebaiknya | Titik coba opt-in, pendaftaran lewat pesan suara, dasbor metrik admin, ringkasan akhir hari, tindak lanjut titik meleset | FR-17, FR-22, FR-46, FR-56, FR-58 |
| Ditunda | Deteksi PKL dari CCTV, Google Places dan BestTime secara langsung, BMKG, pembayaran titik mitra, kota lain, aplikasi native, berbagi data ke lembaga keuangan | Disebut sebagai pengembangan lanjutan di proposal |

**Garis potong bila terlambat** (diterapkan berurutan mulai Kamis 26 November malam): FR-58, lalu FR-56, lalu FR-46, lalu FR-22, lalu FR-17, lalu editor poligon di admin diganti unggah GeoJSON, lalu pengingat pindah (FR-19) dimatikan dan hanya template pagi yang dikirim. Simulator, mode lansia, peta panas, zona larangan, dan mesin skor tidak pernah dipotong.

## 5. User stories dan kriteria penerimaan

Setiap cerita selesai hanya bila semua kriteria penerimaannya lulus sebagai test otomatis (JUnit atau Playwright) atau dicentang di uji kegunaan.

| ID | Sebagai | Saya ingin | Kriteria penerimaan |
| --- | --- | --- | --- |
| US-01 | Pedagang | Menerima jadwal tiap pagi tanpa membuka aplikasi | Template terkirim antara 05.00 dan 05.15 WIB; berisi pin titik pertama, jam mulai dan selesai, tombol Dengarkan dan Libur hari ini |
| US-02 | Pedagang | Mendengar jadwal dalam bahasa sehari-hari | Menekan Dengarkan mengirim pesan suara kurang dari 40 detik dalam 10 detik; jam dibacakan seperti "jam enam pagi" |
| US-03 | Pedagang | Membuka titik di aplikasi peta dengan satu ketukan | Pin membuka Google Maps atau aplikasi peta bawaan di titik yang tepat |
| US-04 | Pedagang | Diingatkan sebelum pindah | Pengingat dengan pin titik berikutnya terkirim 15 menit sebelum jam pindah; bisa dimatikan dari website |
| US-05 | Pedagang | Melapor ramai atau sepi dengan satu ketukan | Setelah tiap titik, tiga tombol Ramai, Biasa, Sepi; laporan tersimpan sekali walau tombol ditekan berulang |
| US-06 | Pedagang | Libur atau berhenti saat dagangan habis | Libur membatalkan seluruh jadwal hari itu; Habis membatalkan sisa jadwal; tidak ada pesan lanjutan hari itu |
| US-07 | Pedagang | Tidak diarahkan ke tempat yang dilarang | Tidak ada pin di trotoar, jalan arteri, halte, jembatan penyeberangan, atau koridor penertiban aktif |
| US-08 | Pedagang | Jadwal menyesuaikan hujan atau acara | Bila hujan diperkirakan di titik berikutnya atau ada acara baru, jadwal dibuat ulang dan dikirim dengan kalimat alasannya |
| US-09 | Pedagang lansia | Memakai website tanpa membaca kecil-kecil | Halaman `/p` memenuhi aturan mode lansia di bagian 19; axe tanpa pelanggaran serius |
| US-10 | Pendamping | Mendaftarkan pedagang tanpa pedagang perlu mengetik | Formulir mengisi dagangan, kendaraan, jam kerja, titik rumah dari peta, nomor WhatsApp opsional, dan persetujuan; pedagang aktif besok paginya |
| US-11 | Pendamping | Melihat jadwal pedagang yang saya dampingi | Jadwal hari ini dan besok terlihat beserta alasannya; pendamping lain tidak bisa melihat pedagang yang bukan dampingannya |
| US-12 | Admin | Menambah zona larangan atau koridor penertiban | Zona berlaku sejak waktu yang ditentukan; jadwal yang terdampak dibuat ulang dalam 5 menit |
| US-13 | Admin | Memverifikasi laporan titik bertuan | Laporan masuk antrean; rekomendasi di sekitar titik ditahan sampai diterima atau ditolak |
| US-14 | Juri | Mencoba alur pedagang tanpa mendaftar | `/coba` memulai sesi pedagang demo; semua tombol dan pesan sama dengan WhatsApp asli; sesi kedaluwarsa setelah 2 jam |
| US-15 | Juri | Memahami kenapa sebuah titik direkomendasikan | Mengetuk sel di `/peta` menampilkan komponen skor, pesaing sejenis, cuaca, dan label kepercayaan |
| US-16 | Tim | Membuktikan akurasi dengan data lapangan | Perintah evaluasi menghasilkan hit rate, korelasi, dan pembandingnya dalam file Markdown di `docs/eval/` |
| US-17 | Pedagang | Masuk ke website dengan sidik jari atau wajah, tanpa menunggu tautan baru | Setelah masuk pertama lewat tautan, satu ajakan mendaftarkan passkey; berikutnya masuk dengan satu ketukan; bila HP tidak mendukung, tombol tidak tampil dan tautan WhatsApp tetap jalan |
| US-18 | Pedagang | Memberi tahu kenapa sebuah titik sepi tanpa mengetik | Setelah menekan Sepi muncul paling banyak dua layar, masing-masing tiga tombol alasan; alasan tersimpan sekali dan boleh dilewati |
| US-19 | Pedagang atau pendamping | Melihat ke mana saja sudah berjualan dan hasilnya | `/p/riwayat` menampilkan 14 hari terakhir (tanggal, tempat, hasil, alasan) dalam huruf besar; pendamping melihat 30 hari |
| US-20 | Tim atau admin | Mengetahui rekomendasi yang meleset dan penyebabnya | Laporan mingguan memuat kalibrasi skor terhadap laporan, daftar titik meleset dengan alasan terbanyak, tingkat kunjungan, hasil harian, dan bisa diunduh CSV |

## 6. Kebutuhan fungsional

Setiap FR punya pemilik sisi (BE, FE, atau keduanya) supaya rencana backend dan frontend bisa dicocokkan baris per baris.

**Akun dan pendampingan**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-01 | Pendaftaran pendamping dengan email dan kata sandi (minimal 10 karakter, dicek dengan Argon2id), verifikasi email ditunda; login admin memakai mekanisme yang sama | BE, FE |
| FR-02 | Pendamping mendaftarkan pedagang: nama panggilan, jenis dagangan, kendaraan, jam mulai dan selesai, hari kerja, titik rumah dipilih di peta, nomor WhatsApp opsional, kelompok usia (di bawah 60 atau 60 ke atas), dan centang persetujuan atas nama pedagang | BE, FE |
| FR-03 | Tautan masuk pedagang: token acak 32 byte, berlaku 15 menit, sekali pakai, dikirim lewat WhatsApp atau ditampilkan sebagai QR di halaman pendamping; sesi pedagang 30 hari | BE, FE |
| FR-04 | Pedagang dan pendamping mengubah jam kerja, hari libur tetap, pengingat pindah (nyala atau mati), dan titik coba (ikut atau tidak) | BE, FE |
| FR-05 | Cabut persetujuan: data pribadi pedagang dihapus, laporan dianonimkan; bisa dari pedagang atau pendamping | BE, FE |
| FR-48 | Login passkey (WebAuthn) untuk semua peran. Pedagang mendaftarkan passkey dengan sidik jari, wajah, atau PIN layar HP setelah masuk pertama lewat tautan; berikutnya cukup menekan "Masuk dengan sidik jari". Pendamping dan admin juga memakai passkey | BE, FE |
| FR-49 | Kelola passkey: daftar perangkat (label, tanggal dibuat, terakhir dipakai), ganti label, hapus. Pendamping bisa mencabut semua passkey pedagang dampingan bila HP hilang; semua sesi pedagang itu ikut diakhiri | BE, FE |
| FR-50 | Admin dan superadmin wajib passkey: setelah passkey pertama terdaftar, login admin dengan kata sandi ditolak dengan `PASSKEY_REQUIRED`; pemulihan hanya lewat superadmin dan tercatat di audit | BE, FE |
| FR-51 | Cadangan: tautan masuk WhatsApp (FR-03) dan kata sandi pendamping tetap tersedia untuk HP tanpa kunci layar, browser tanpa dukungan WebAuthn, atau passkey yang hilang | BE, FE |

**Data dan skor**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-06 | Grid H3 resolusi 9 dan POI Jakarta Selatan dimuat dari seed hasil pipeline data | BE |
| FR-07 | Skor dasar per sel, jam, jenis dagangan, dan jenis hari dihitung ulang setiap hari pukul 02.00 dan setelah data atau parameter berubah | BE |
| FR-08 | Pengali cuaca (Open-Meteo, per jam) dan pengali acara diterapkan saat jadwal dibuat | BE |
| FR-09 | Zona larangan dan koridor penertiban aktif adalah filter keras: titik singgah di dalamnya tidak pernah menjadi kandidat | BE |
| FR-10 | Pin hanya boleh jatuh di titik singgah legal (jalan lingkungan, lokbin, loksem, titik mitra) | BE |
| FR-11 | Setiap titik punya komponen skor dan kalimat alasan yang dibuat dari templat deterministik | BE, FE |
| FR-12 | Label kepercayaan `PERKIRAAN` atau `DIDUKUNG_LAPORAN` per titik | BE, FE |

**Jadwal dan rute**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-13 | Jadwal harian dibuat pukul 04.30 WIB untuk semua pedagang aktif, berurutan dengan prioritas yang digilir setiap hari | BE |
| FR-14 | Rute utama dan rute cadangan dengan titik pertama yang berbeda | BE |
| FR-15 | Jangkauan per kendaraan: gerobak 1 km, sepeda 3 km, motor 6 km dari rumah (bisa diubah admin) | BE |
| FR-16 | Jadwal dibuat ulang saat cuaca berubah, acara atau zona ditambah, pedagang libur atau habis; versi jadwal naik dan pesan perubahan dikirim | BE |
| FR-17 | Titik coba untuk pedagang yang ikut: maksimal satu per hari, ditandai jelas | BE, FE |

**WhatsApp**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-18 | Template `mangkal_jadwal_pagi` pukul 05.00 | BE |
| FR-19 | Template `mangkal_pengingat_pindah` 15 menit sebelum pindah, bila pengingat menyala | BE |
| FR-20 | Pesan tombol Ramai, Biasa, Sepi dikirim saat jam sebuah titik selesai, bila jendela 24 jam terbuka | BE |
| FR-21 | Tombol Dengarkan mengirim pesan suara jadwal (OGG Opus) dari TTS, disimpan per versi jadwal | BE |
| FR-22 | Pendaftaran lewat pesan suara: transkripsi, ekstraksi profil, konfirmasi tiga tombol | BE |
| FR-23 | Webhook memverifikasi tanda tangan `X-Hub-Signature-256` dan mengabaikan pesan duplikat berdasarkan ID pesan | BE |
| FR-24 | Semua pengiriman lewat tabel outbox dengan retry eksponensial maksimal 5 kali | BE |
| FR-25 | Batas maksimal 6 pesan bisnis per pedagang per hari, di luar balasan atas ketukan pedagang | BE |

**Website pedagang (mode lansia)**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-26 | `/p` menampilkan titik sekarang atau berikutnya, jam, tombol Buka di Maps, Dengarkan | FE |
| FR-27 | `/p/jadwal` menampilkan semua titik hari ini dalam huruf besar | FE |
| FR-28 | Audio diputar lewat tombol, memakai file yang sama dengan WhatsApp | FE, BE |
| FR-29 | Tombol Ramai, Biasa, Sepi untuk titik yang sudah lewat atau sedang berjalan | FE, BE |
| FR-30 | Tombol Libur hari ini dan Dagangan habis dengan konfirmasi | FE, BE |
| FR-31 | Jadwal dan audio hari ini tersimpan untuk dibuka tanpa sinyal | FE |

**Simulator dan peta publik**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-32 | `/coba` menampilkan simulator chat WhatsApp yang memakai mesin percakapan yang sama dengan webhook asli, dengan pedagang demo dan jam simulasi yang bisa dimajukan | FE, BE |
| FR-33 | `/peta` menampilkan peta panas skor per jam per jenis dagangan; tidak pernah menampilkan lokasi pedagang perorangan | FE, BE |
| FR-34 | Mengetuk sel menampilkan penjelasan skor | FE, BE |
| FR-35 | `/tentang-data` memuat atribusi OSM, Foursquare, Overture, Open-Meteo, dan cara kerja skor | FE |

**Laporan dan pembelajaran**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-36 | Laporan disimpan relatif terhadap rata-rata laporan pedagang itu sendiri | BE |
| FR-37 | Kualitas sel diperbarui dengan empirical Bayes setiap ada laporan | BE |
| FR-38 | Bobot satu pedagang per sel dibatasi per minggu; laporan yang menyimpang jauh dari median sel ditandai | BE |
| FR-39 | Pedagang bisa membagikan lokasi lalu memilih "Dilarang di sini" atau "Ada pungutan"; titik ditahan sampai diverifikasi admin | BE, FE |
| FR-52 | Alasan laporan Sepi: Orangnya sedikit, Banyak saingan, Hujan, Disuruh pindah atau ada pungutan, Tidak jadi ke sana. Pilihan muncul bertahap, maksimal tiga tombol per pesan atau layar; teks atau pesan suara dalam 10 menit setelah pertanyaan disimpan sebagai alasan Lainnya; alasan boleh dilewati | BE, FE |
| FR-53 | Alasan menentukan cara laporan dipakai model (aturan di bagian 14): Hujan, Disuruh pindah atau ada pungutan, dan Tidak jadi ke sana tidak menurunkan kualitas sel; Banyak saingan menambah umpan balik kompetisi; Disuruh pindah atau ada pungutan berlanjut ke alur FR-39 | BE |
| FR-54 | Riwayat kunjungan: setiap titik jadwal punya status Didatangi, Tidak didatangi, atau Tidak diketahui beserta buktinya; pedagang bisa menandai "Saya jualan di sini" dengan membagikan lokasi, yang disimpan sebagai sel H3 tanpa koordinat mentah | BE, FE |
| FR-55 | `/p/riwayat` menampilkan 14 hari terakhir (tanggal, tempat, hasil, alasan) dalam huruf besar; pendamping melihat 30 hari di `/pendamping/[id]` | FE, BE |
| FR-56 | Ringkasan akhir hari: satu pertanyaan "Dibanding hari biasa, hari ini?" dengan tombol Lebih laku, Sama saja, Kurang laku, dikirim 30 menit setelah titik terakhir bila jendela 24 jam terbuka; juga bisa dijawab di `/p/riwayat` | BE, FE |

**Admin dan evaluasi**

| ID | Kebutuhan | Sisi |
| --- | --- | --- |
| FR-40 | Kelola zona larangan: gambar poligon atau garis di peta, atau unggah GeoJSON | FE, BE |
| FR-41 | Kelola koridor penertiban dengan tanggal mulai dan selesai | FE, BE |
| FR-42 | Kelola acara: lokasi, radius, waktu, pengali permintaan | FE, BE |
| FR-43 | Kelola titik singgah dan titik mitra (pemilik, kapasitas, jam, kontak) | FE, BE |
| FR-44 | Antrean moderasi laporan titik bertuan dan laporan yang ditandai | FE, BE |
| FR-45 | Buat ulang jadwal untuk satu pedagang, satu wilayah, atau semua | FE, BE |
| FR-46 | Dasbor metrik: jumlah pedagang aktif, pesan terkirim, laporan, M1 dan M2 terakhir | FE, BE |
| FR-47 | Impor CSV wawancara lapangan dan hitung metrik evaluasi | BE |
| FR-57 | `/admin/analisis`: laporan rekomendasi per minggu dengan filter wilayah, dagangan, dan jam. Isinya kalibrasi (persentil skor dibanding hasil laporan), daftar titik meleset (skor 70 ke atas, minimal 3 laporan yang dihitung, dan lebih dari separuhnya Sepi) beserta alasan terbanyak, sebaran alasan, tingkat kunjungan, tren hasil harian, dan lokasi "Saya jualan di sini" yang sering muncul. Bisa diunduh CSV | FE, BE |
| FR-58 | Tindak lanjut titik meleset: admin menurunkan prioritas titik, menandai banyak saingan, mengusulkan zona, atau mengabaikan selama 4 minggu; setiap tindakan tercatat, bisa dibatalkan, dan dibaca mesin skor saat jadwal dibuat | FE, BE |
| FR-59 | `AnalysisJob` setiap Senin 03.30 (dan bisa dipicu admin) menyimpan snapshot laporan analisis di `analysis_reports`; `./gradlew :api:evaluate` ikut menulis M13 sampai M15 bila data pilot ada | BE |

## 7. Kebutuhan non-fungsional

| ID | Area | Kebutuhan |
| --- | --- | --- |
| NFR-01 | Performa | Buat jadwal satu pedagang p95 di bawah 800 ms; seluruh pedagang wilayah demo (hingga 200) selesai di bawah 2 menit |
| NFR-02 | Performa | API baca p95 di bawah 300 ms; peta panas satu jam (sekitar 1.300 sel) di bawah 150 KB terkompresi |
| NFR-03 | Ketersediaan | Satu VPS, Docker Compose, restart otomatis; monitor uptime 5 menit; cadangan basis data harian dan satu kali uji pulih sebelum submit |
| NFR-04 | Keamanan | Sesi di cookie HttpOnly, Secure, SameSite=Lax; CSRF aktif untuk semua permintaan yang mengubah data; rate limit per IP dan per akun; header keamanan (CSP ketat, HSTS) |
| NFR-05 | Privasi | Lokasi rumah dan nomor pedagang tidak pernah keluar dari API selain ke pemiliknya, pendampingnya, dan admin; peta publik hanya agregat skor |
| NFR-06 | Aksesibilitas | WCAG 2.2 AA untuk semua halaman; aturan mode lansia di bagian 19 untuk `/p` |
| NFR-07 | Biaya | Hanya layanan gratis atau kuota gratis selama lomba: nomor tes WhatsApp, Open-Meteo non-komersial, tile peta gratis, TTS dalam kuota gratis |
| NFR-08 | Keterujian | Paket `scoring` dan `planner` murni Java tanpa dependensi Spring, dijaga dengan ArchUnit; cakupan uji keduanya minimal 85% baris |
| NFR-09 | Keterlacakan | Setiap jadwal menyimpan versi model, versi data, dan komponen skor per titik sehingga bisa dijelaskan ulang |
| NFR-10 | Zona waktu | Semua waktu disimpan sebagai `timestamptz` UTC; logika jadwal memakai `Asia/Jakarta` |
| NFR-11 | Bahasa | Antarmuka bahasa Indonesia; teks hanya dari berkas i18n di frontend dan berkas pesan di backend |
| NFR-12 | Lisensi | Atribusi data terbuka tampil di website dan README; berkas `THIRD_PARTY_LICENSES` di repo |

## 8. Peta situs dan inventaris layar

Ada empat area: publik, pedagang, pendamping, dan admin. Semua rute di bawah dilayani SvelteKit sebagai SPA; Spring Boot mengembalikan `index.html` untuk semua jalur selain `/api/**`, `/webhooks/**`, `/media/**`, `/webauthn/**`, `/login/webauthn`, dan berkas statis.

| Rute | Peran | Isi utama |
| --- | --- | --- |
| `/` | Publik | Masalah dalam satu kalimat, cara kerja tiga langkah, tombol "Coba sebagai pedagang" dan "Lihat peta", angka validasi lapangan |
| `/coba` | Publik | Simulator chat WhatsApp dalam bingkai HP; panel samping "Majukan jam" (04.30, 05.00, jam pindah, jam selesai titik) dan "Buka mode lansia" |
| `/peta` | Publik | Peta panas H3 per jam, pilihan jenis dagangan dan jenis hari, penggeser jam, laci penjelasan sel |
| `/tentang-data` | Publik | Sumber data, lisensi, rumus skor dalam bahasa awam, keterbatasan |
| `/privasi` | Publik | Data yang disimpan, alasan, masa simpan, cara mencabut persetujuan |
| `/masuk`, `/daftar` | Publik | Tombol utama "Masuk dengan sidik jari" (passkey) untuk semua peran; cadangan: minta tautan WhatsApp (pedagang) atau email dan kata sandi (pendamping); daftar pendamping |
| `/m/[token]` | Publik | Menukar tautan masuk pedagang menjadi sesi, menawarkan passkey sekali bila HP mendukung, lalu ke `/p` |
| `/p` | Pedagang | Kartu titik sekarang, Buka di Maps, Dengarkan, tombol lapor, Libur, Habis |
| `/p/jadwal` | Pedagang | Daftar titik hari ini dengan jam dan alasan singkat |
| `/p/riwayat` | Pedagang | 14 hari terakhir, satu kartu per hari: tempat, hasil, alasan, dan hasil harian; tombol "Saya jualan di sini" dan pertanyaan hasil akhir hari |
| `/p/atur` | Pedagang | Jam kerja, pengingat pindah, titik coba, masuk dengan sidik jari (daftar atau hapus passkey), cabut persetujuan; huruf besar, maksimal tiga pilihan per layar |
| `/pendamping` | Pendamping | Daftar pedagang dampingan dan status hari ini |
| `/pendamping/baru` | Pendamping | Formulir pendaftaran pedagang dengan pemilih titik rumah di peta |
| `/pendamping/[id]` | Pendamping | Jadwal hari ini dan besok, laporan terakhir, pengaturan, kirim tautan masuk atau tampilkan QR, riwayat kunjungan 30 hari, cabut passkey bila HP hilang |
| `/akun` | Pendamping, Admin | Passkey milik sendiri (tambah, beri label, hapus), ganti kata sandi pendamping, keluar dari semua perangkat |
| `/admin` | Admin | Ringkasan dan dasbor metrik |
| `/admin/zona` | Admin | Peta dengan alat gambar untuk zona larangan dan koridor penertiban, daftar dan masa berlaku |
| `/admin/titik` | Admin | Titik singgah dan titik mitra |
| `/admin/acara` | Admin | Acara dengan lokasi, radius, waktu, pengali |
| `/admin/laporan` | Admin | Antrean moderasi laporan titik bertuan dan laporan yang ditandai |
| `/admin/evaluasi` | Admin | Unggah CSV wawancara, jalankan evaluasi, lihat hasil |
| `/admin/analisis` | Admin | Laporan rekomendasi mingguan: kalibrasi, titik meleset dan alasannya, sebaran alasan, tingkat kunjungan, hasil harian, unduh CSV, tindak lanjut titik |

**State wajib di setiap layar data:** memuat (skeleton, bukan spinner kosong), kosong (kalimat penjelas dan satu aksi), galat (pesan manusiawi dan tombol coba lagi), dan luring (khusus `/p`: data terakhir dengan keterangan jam simpan).

## 9. Konten, microcopy, dan template WhatsApp

Semua teks untuk pedagang ditulis seperti tetangga yang sopan bicara: pendek, memakai "Pak" atau "Bu", tanpa istilah teknis seperti sel, skor, atau algoritma.

**Aturan bahasa**

- Satu kalimat satu informasi, paling banyak 15 kata.
- Jam ditulis "06.00" di teks, tapi dibacakan "jam enam pagi" di audio. Pembagian waktu: pagi 04.00 sampai 10.59, siang 11.00 sampai 14.59, sore 15.00 sampai 17.59, malam 18.00 sampai 03.59.
- Nama titik memakai patokan yang dikenal, misalnya "depan SD Tebet Barat 01" atau "ujung Gang Mawar dekat masjid". Patokan diambil dari POI terdekat dalam 80 meter.
- Tidak pernah menjanjikan hasil: "biasanya ramai", bukan "pasti ramai".
- Label kepercayaan untuk pedagang: "Perkiraan" dan "Sudah terbukti ramai".

**Template WhatsApp** (kategori Utility, bahasa `id`, diajukan Sabtu 21 November malam)

| Nama | Header | Isi | Tombol |
| --- | --- | --- | --- |
| `mangkal_jadwal_pagi` | Lokasi (titik pertama) | Selamat pagi, {{1}}. Hari ini mulai di {{2}}, jam {{3}} sampai {{4}}. Ada {{5}} titik hari ini. | Balas cepat: "Dengarkan", "Libur hari ini" |
| `mangkal_pengingat_pindah` | Lokasi (titik berikutnya) | {{1}}, sebentar lagi pindah ke {{2}}. Mulai jam {{3}}. | Balas cepat: "Dengarkan", "Habis" |
| `mangkal_jadwal_berubah` | Lokasi (titik pengganti) | {{1}}, jadwal berubah karena {{2}}. Titik berikutnya {{3}}, jam {{4}}. | Balas cepat: "Dengarkan" |
| `mangkal_tautan_masuk` | Teks: Mangkal | {{1}}, ini tautan untuk membuka jadwal di HP. Berlaku 15 menit. | Tombol URL ke `/m/{{token}}` |

**Pesan dalam jendela 24 jam** (pesan biasa, dikirim hanya bila pedagang membalas dalam 24 jam terakhir)

| Pemicu | Pesan |
| --- | --- |
| Tombol Dengarkan | Pesan suara jadwal, lalu teks: "Kalau mau dengar lagi, tekan Dengarkan." |
| Jam titik selesai | "Tadi di {{titik}} bagaimana, Pak?" dengan tombol Ramai, Biasa, Sepi |
| Laporan diterima | "Terima kasih, Pak. Laporan ini membantu pedagang lain juga." |
| Libur hari ini | "Baik, Pak. Hari ini tidak ada jadwal. Sampai besok." |
| Habis | "Alhamdulillah, Pak. Sisa jadwal hari ini dibatalkan." |
| Pesan yang tidak dikenali | "Maaf, Pak. Tekan salah satu tombol ya." diikuti tombol yang relevan |

**Templat alasan titik** (dipilih dari komponen skor terbesar, maksimal dua alasan)

| Komponen dominan | Kalimat |
| --- | --- |
| Kantor saat jam istirahat | "dekat {{n}} kantor saat jam istirahat" |
| Sekolah saat jam pulang | "dekat sekolah saat jam pulang" |
| Kos atau permukiman malam | "banyak kos, ramai malam hari" |
| Taman akhir pekan | "taman ramai di akhir pekan" |
| Pesaing sedikit | "hanya {{n}} pedagang {{dagangan}} lain di sekitar" |
| Laporan pedagang | "pedagang lain melaporkan ramai di jam ini" |
| Cuaca | "titik teduh, aman kalau hujan" |

**Microcopy website kunci**

| Tempat | Teks |
| --- | --- |
| Tombol peta di `/p` | Buka di Maps |
| Tombol audio | Dengarkan jadwal |
| Konfirmasi libur | Hari ini libur? Jadwal hari ini akan dibatalkan. \[Ya, libur\] \[Tidak jadi\] |
| Luring di `/p` | Sinyal sedang hilang. Ini jadwal terakhir, disimpan jam {{jam}}. |
| Kosong di `/pendamping` | Belum ada pedagang. \[Daftarkan pedagang\] |
| Galat umum | Ada gangguan sebentar. \[Coba lagi\] |
| Tombol masuk utama | Masuk dengan sidik jari |
| Ajakan setelah masuk lewat tautan | Biar besok tidak perlu tautan lagi, pakai sidik jari HP ini untuk masuk? \[Pakai sidik jari\] \[Nanti saja\] |
| Passkey berhasil dibuat | Sudah. Besok cukup tekan "Masuk dengan sidik jari". |
| HP tidak mendukung | HP ini belum bisa masuk dengan sidik jari. Pakai tautan dari WhatsApp ya. |
| Passkey gagal atau dibatalkan | Belum berhasil. \[Coba lagi\] \[Kirim tautan ke WhatsApp\] |
| Pertanyaan alasan setelah Sepi | Maaf ya, Pak, sepi. Kira-kira kenapa? \[Orangnya sedikit\] \[Banyak saingan\] \[Alasan lain\] |
| Layar Alasan lain | \[Hujan\] \[Disuruh pindah atau ada pungutan\] \[Tidak jadi ke sana\] |
| Setelah alasan | Terima kasih, Pak. Ini jadi bahan untuk jadwal berikutnya. |
| Ringkasan akhir hari | Dibanding hari biasa, hari ini? \[Lebih laku\] \[Sama saja\] \[Kurang laku\] |
| Jualan di luar jadwal | Bapak jualan di sini hari ini? \[Ya, catat\] \[Batal\] |
| Kosong di `/p/riwayat` | Belum ada riwayat. Riwayat muncul setelah Bapak melapor. |

## 10. Arsitektur sistem

Satu aplikasi Spring Boot melayani website, API, webhook, dan pekerjaan terjadwal, dengan PostgreSQL sebagai satu-satunya basis data. Frontend dan backend hanya terhubung lewat API REST di domain yang sama; frontend tidak pernah mengakses basis data langsung.

```text
Browser: SvelteKit SPA + PWA            WhatsApp Cloud API
        | HTTPS, origin sama                 | webhook masuk, kirim pesan
        v                                    v
+-------------------------------------------------------------------+
| Spring Boot 4.1 (satu JAR, satu container)                        |
|  web      : SPA statis, /api/v1/**, /webhooks/whatsapp, /media/** |
|  modul    : auth, vendor, companion, admin, map, plan, report,    |
|             conversation, channel (whatsapp, simulator), voice,   |
|             weather, data, evaluation                             |
|  murni    : scoring, planner (tanpa Spring, dijaga ArchUnit)      |
|  embedded : GraphHopper, graf OSM Jakarta di disk                 |
|  pekerjaan: @Scheduled + tabel outbox_jobs (FOR UPDATE SKIP LOCKED)|
+-------------------------------------------------------------------+
        | JDBC (HikariCP)                    | HTTPS keluar
        v                                    v
PostgreSQL 16 + PostGIS              Open-Meteo, Google Cloud TTS dan STT,
(data, sesi, antrean, cache skor)    API LLM (opsional, ekstraksi profil suara)
Volume: /data/media (audio), /data/graph (GraphHopper), /data/backup
```

**Alur utama**

1. **02.00** `BaseScoreJob` menghitung ulang skor dasar semua sel untuk setiap jenis dagangan, jenis hari, dan jam, lalu menulis `cell_base_score`.
2. **04.30** `DailyPlanJob` mengambil cuaca per jam, mengurutkan pedagang dengan prioritas bergilir, memanggil planner per pedagang, menyimpan `daily_plans` dan `plan_stops`, menambah okupansi untuk pedagang berikutnya, lalu mengantrekan pesan di `outbox_jobs`.
3. **05.00 dan seterusnya** `OutboxWorker` mengirim template pagi, pengingat pindah, dan pertanyaan laporan sesuai `run_at`.
4. **Webhook** menerima ketukan tombol, lokasi, atau pesan suara, lalu meneruskannya ke `ConversationService`. Simulator di `/coba` memanggil layanan yang sama lewat `SimulatorChannel`.
5. **Laporan** memperbarui `cell_quality`, yang dipakai jadwal hari berikutnya.
6. **Perubahan admin** (zona, koridor, acara) memicu `ReplanService` untuk jadwal hari ini yang terdampak, lalu mengirim `mangkal_jadwal_berubah`.

**Keputusan arsitektur**

| ID | Keputusan | Alasan |
| --- | --- | --- |
| ADR-01 | Modular monolith dalam satu JAR | Waktu tujuh hari dan satu VPS; batas modul dijaga dengan paket dan ArchUnit |
| ADR-02 | SPA disajikan Spring dari origin yang sama | Tanpa CORS, cookie sesi aman, satu link untuk juri |
| ADR-03 | PostgreSQL satu-satunya penyimpanan: Spring Session JDBC, outbox di tabel, cache skor di tabel; Caffeine hanya cache memori proses | Sesuai keputusan tim, tanpa Redis atau broker |
| ADR-04 | GraphHopper dijalankan embedded | Waktu tempuh tanpa API berbayar. Spike di hari pertama: bila dependensinya bentrok dengan Spring Boot 4 (misalnya Jackson), jalankan `graphhopper-web` sebagai container kedua dan panggil lewat HTTP |
| ADR-05 | Indeks H3 dihitung di Java (`h3-java`) dan disimpan sebagai `bigint` | Image `postgis/postgis` standar cukup, tanpa ekstensi tambahan |
| ADR-06 | Kalimat alasan dari templat, bukan LLM | Penjelasan selalu sesuai angka; LLM hanya opsional untuk ekstraksi profil dari pesan suara |
| ADR-07 | `MessagingChannel` sebagai antarmuka dengan dua implementasi: `WhatsAppChannel` dan `SimulatorChannel` | Juri mencoba alur yang benar-benar sama dengan pedagang |
| ADR-09 | Login passkey memakai dukungan bawaan Spring Security 7.1 (`spring-security-webauthn`) dengan repositori JDBC; tautan WhatsApp dan kata sandi pendamping menjadi cadangan | Tahan phishing, paling mudah untuk lansia (sidik jari), tanpa layanan pihak ketiga, tetap satu basis data. ADR-08 disediakan untuk keputusan spike GraphHopper |
| ADR-10 | Alasan laporan berupa kode tetap, bukan teks bebas, dan setiap kode punya aturan sendiri dalam pembaruan model | Lansia cukup menekan tombol, analisis bisa dihitung, dan sepi karena hujan atau karena tidak jadi datang tidak merusak penilaian lokasi |

## 11. Struktur repo dan konvensi kode

Satu repo publik bernama `mangkal-lima` berbentuk monorepo: `apps/api` untuk Spring Boot dan `apps/app` untuk SvelteKit. Hasil build frontend disalin ke resource statis backend saat build, sehingga yang dideploy hanya satu image.

```text
(root repo mangkal-lima)
+-- apps/
|   +-- api/                         Spring Boot 4.1, Java 21, Gradle Kotlin DSL
|   |   +-- src/main/java/id/mangkal/
|   |   |   +-- common/              ProblemDetail, waktu, ID, konfigurasi web (SPA fallback), keamanan
|   |   |   +-- auth/                login, logout, tautan masuk, passkey, sesi
|   |   |   +-- vendor/              profil pedagang, persetujuan, endpoint /me
|   |   |   +-- companion/           endpoint pendamping
|   |   |   +-- admin/               zona, koridor, acara, titik singgah, titik mitra, moderasi
|   |   |   +-- geo/                 H3 (h3-java), PostGIS, TravelTimeService (GraphHopper)
|   |   |   +-- scoring/             MURNI: DemandModel, CompetitionModel, Multipliers, ReasonBuilder
|   |   |   +-- planner/             MURNI: OrienteeringPlanner, PlanRequest, PlanResult
|   |   |   +-- plan/                DailyPlanJob, ReplanService, query jadwal
|   |   |   +-- map/                 peta panas dan penjelasan sel
|   |   |   +-- report/              laporan, alasan, riwayat kunjungan, empirical Bayes, penandaan
|   |   |   +-- conversation/        ConversationService, mesin state, MessagingChannel
|   |   |   +-- channel/whatsapp/    webhook, verifikasi tanda tangan, klien Cloud API
|   |   |   +-- channel/simulator/   sesi simulator, jam simulasi
|   |   |   +-- voice/               TTS, STT, penyimpanan audio, ekstraksi profil
|   |   |   +-- weather/             klien Open-Meteo
|   |   |   +-- jobs/                outbox worker, penjadwal
|   |   |   +-- data/                pemuat seed, BaseScoreJob
|   |   |   +-- evaluation/          impor wawancara, metrik, laporan analisis mingguan
|   |   +-- src/main/resources/
|   |   |   +-- db/migration/        Flyway V1__init.sql dan seterusnya
|   |   |   +-- messages/id.properties   teks WhatsApp dan alasan
|   |   |   +-- model/               time-profiles.yml, product-affinity.yml, params.yml
|   |   |   +-- graphhopper/         gerobak.json, sepeda.json, motor.json
|   |   +-- src/test/java/...        unit, ArchUnit, Testcontainers
|   +-- app/                         SvelteKit 2, Svelte 5, TypeScript, Tailwind
|       +-- src/lib/api/             tipe hasil openapi-typescript dan klien fetch
|       +-- src/lib/components/      komponen dasar dan komponen lansia
|       +-- src/lib/features/        peta, coba, pedagang, pendamping, admin
|       +-- src/lib/i18n/id.json
|       +-- src/routes/
|       +-- tests/                   Playwright dan axe
+-- data/
|   +-- prep/                        skrip Python (DuckDB, osmium) untuk OSM, Foursquare, Overture
|   +-- seed/                        CSV hasil: cells, pois, stop_points, zones_osm
|   +-- eval/                        interviews.csv
+-- docs/                            prd.md, plan.md, api/, eval/ (checklist ada di apps/*/PLAN.md)
+-- referensi_desain/                acuan tampilan 17 layar (HTML, hanya acuan visual)
+-- deploy/                          Dockerfile, docker-compose.prod.yml, Caddyfile, backup.sh
+-- docker-compose.yml               PostgreSQL + PostGIS untuk pengembangan
+-- .github/workflows/ci.yml
+-- README.md, THIRD_PARTY_LICENSES
```

**Integrasi build.** `apps/app` dibangun dengan `adapter-static` dan `fallback: 'index.html'`. Task Gradle `:api:bundleApp` menjalankan `npm ci && npm run build` di `apps/app` lalu menyalin `apps/app/build` ke `build/resources/main/static`. Dockerfile multi-stage: Node untuk web, Gradle untuk API, lalu JRE 21 untuk runtime.

**Kontrak API.** springdoc-openapi menghasilkan `/api/v1/openapi.json`. Task ./gradlew :api:exportOpenApi menyalinnya ke `docs/api/openapi.json`, dan `npm run gen:api` membangkitkan tipe TypeScript. Selama endpoint belum jadi, frontend memakai mock MSW dari docs/api/examples, yang juga menjadi fixture uji kontrak backend.

| Area | Aturan |
| --- | --- |
| Komentar | Tidak ada komentar di kode, baik Java maupun TypeScript |
| Java | Java 21; record untuk DTO; constructor injection; tanpa Lombok; format Spotless (palantir-java-format) |
| Persistensi | Spring Data JPA dengan Hibernate Spatial untuk entitas; `JdbcClient` untuk kueri spasial berat dan muat massal; Flyway untuk skema |
| Paket murni | `scoring` dan `planner` dilarang mengimpor `org.springframework..`, `jakarta.persistence..`, dan paket I/O; diuji ArchUnit |
| API | Prefiks `/api/v1`; JSON camelCase; waktu ISO-8601 dengan offset; jam dalam format `HH:mm` zona Jakarta; galat RFC 9457 dengan properti `code` |
| ID | UUID v7 dibuat di Java |
| Frontend | TypeScript strict, runes untuk state, tanpa store global selain sesi; semua teks dari `id.json`; tanpa tanda pisah panjang |
| Git | Pesan commit gitmoji dan bahasa Inggris yang menyebut pekerjaan nyata; tanpa trailer apa pun |
| Test edge case | Nama `EC_<ID>_<Nama>` di JUnit dan tag `@ec-<id>` di Playwright |

### Aturan clean code

Aturan ini berlaku untuk backend dan frontend, dicek di CI, dan menjadi bagian dari "selesai" setiap tugas. Aturan keamanan ada di bagian 18 dan aturan performa di bagian 19.

| Area | Aturan | Penjaga otomatis |
| --- | --- | --- |
| Tanggung jawab | Satu kelas atau modul satu alasan untuk berubah; method maksimal 30 baris, maksimal 4 parameter (lebih dari itu pakai record); kelas maksimal 300 baris; komponen Svelte maksimal 200 baris dengan logika dipindah ke `*.svelte.ts` | Checkstyle (`MethodLength`, `ParameterNumber`, `FileLength`), ESLint `max-lines` |
| Kompleksitas | Cyclomatic complexity maksimal 10 per method atau fungsi; nesting maksimal 3 tingkat, pakai guard clause | Checkstyle `CyclomaticComplexity`, ESLint `complexity`, `max-depth` |
| Penamaan | Nama menjelaskan maksud; tanpa singkatan kecuali istilah domain (H3, POI, OSM); boolean diawali `is`, `has`, `can` | Review |
| Angka ajaib | Semua konstanta model di `model/params.yml` atau konstanta bernama; tidak ada angka lepas di logika | Checkstyle `MagicNumber`, ESLint `no-magic-numbers` (kecuali 0, 1, -1) |
| Immutability | Record dan field `final`; koleksi dikembalikan dengan `List.copyOf`; objek domain tanpa setter; di frontend `const` dan data tidak dimutasi di luar state runes | Error Prone, ESLint `prefer-const` |
| Null | Anotasi JSpecify `@NullMarked` per paket; pencarian mengembalikan `Optional`, koleksi kosong alih-alih null; TypeScript tanpa `any` dan tanpa non-null assertion | NullAway, `@typescript-eslint/no-explicit-any`, `no-non-null-assertion` |
| Lapisan | Controller ke service ke repository, tidak boleh melompat; entitas JPA tidak pernah keluar dari service (API memakai DTO record); paket `scoring` dan `planner` murni | ArchUnit |
| Galat | Exception domain dipetakan ke ProblemDetail di satu `@RestControllerAdvice`; tidak ada `catch (Exception)` kecuali di batas sistem; tidak ada galat yang ditelan diam-diam | Error Prone, review |
| Transaksi | `@Transactional` hanya di service; baca memakai `readOnly = true`; tidak ada panggilan HTTP keluar di dalam transaksi | ArchUnit, review |
| Duplikasi | Logika yang sama di tiga tempat wajib diekstrak; abstraksi baru hanya bila ada dua pemakai nyata | Review |
| Kode mati | Tidak ada kode yang dikomentari, impor tak terpakai, atau fungsi tak terpanggil | Spotless, ESLint `no-unused-vars`, `svelte-check` |
| Test | Pola Arrange-Act-Assert, satu perilaku per test, nama test menjelaskan perilaku | Review |

Alat yang dipasang di hari pertama: Spotless (palantir-java-format), Checkstyle dengan aturan di atas saja, Error Prone dengan NullAway, ArchUnit, ESLint (typescript-eslint strict dan eslint-plugin-svelte), Prettier, dan `svelte-check` dengan nol peringatan. CI gagal bila salah satunya merah.

## 12. Skema basis data PostgreSQL dan PostGIS

Skema di bawah adalah isi `V1__init.sql`. Enum disimpan sebagai `text` dengan `CHECK` supaya mudah dipetakan JPA; semua koordinat memakai `geography` SRID 4326; indeks H3 resolusi 9 disimpan sebagai `bigint`. Tabel Spring Session dibuat di `V2__spring_session.sql` dari skema PostgreSQL resmi Spring Session JDBC.

```sql
create extension if not exists postgis;
create extension if not exists citext;

create table app_users (
  id uuid primary key,
  email citext unique,
  phone_e164 text unique,
  password_hash text,
  role text not null check (role in ('VENDOR','COMPANION','ADMIN','SUPERADMIN')),
  display_name text not null,
  created_at timestamptz not null default now(),
  disabled_at timestamptz
);

create table vendors (
  id uuid primary key,
  user_id uuid unique references app_users(id) on delete set null,
  nickname text not null,
  product text not null check (product in ('KOPI','MINUMAN','JAJANAN','MAKANAN_BERAT','BUAH','LAINNYA')),
  vehicle text not null check (vehicle in ('GEROBAK','SEPEDA','MOTOR')),
  age_group text not null check (age_group in ('UNDER_60','AGE_60_PLUS')),
  home geography(Point,4326) not null,
  home_cell bigint not null,
  work_start time not null,
  work_end time not null,
  work_days smallint not null default 127,
  wa_phone_e164 text,
  send_to_companion boolean not null default false,
  reminders_enabled boolean not null default true,
  trial_opt_in boolean not null default false,
  baseline_report real not null default 0,
  status text not null default 'ACTIVE' check (status in ('ACTIVE','PAUSED','DELETED')),
  is_demo boolean not null default false,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index vendors_home_gix on vendors using gist (home);

create table companion_links (
  companion_id uuid not null references app_users(id) on delete cascade,
  vendor_id uuid not null references vendors(id) on delete cascade,
  relation text,
  created_at timestamptz not null default now(),
  primary key (companion_id, vendor_id)
);

create table consents (
  id uuid primary key,
  vendor_id uuid not null references vendors(id) on delete cascade,
  kind text not null check (kind in ('DATA_PROCESSING','WHATSAPP','PILOT_STUDY')),
  granted_by uuid references app_users(id),
  granted_at timestamptz not null,
  revoked_at timestamptz
);

create table login_links (
  token_hash bytea primary key,
  user_id uuid not null references app_users(id) on delete cascade,
  expires_at timestamptz not null,
  used_at timestamptz
);

create table h3_cells (
  cell bigint primary key,
  boundary geography(Polygon,4326) not null,
  center geography(Point,4326) not null,
  kelurahan text,
  poi_count integer not null default 0,
  in_service_area boolean not null default true
);

create table pois (
  id uuid primary key,
  source text not null check (source in ('FSQ','OVERTURE','OSM','ADMIN')),
  source_id text not null,
  name text,
  category text not null,
  competes_with text,
  geom geography(Point,4326) not null,
  cell bigint not null references h3_cells(cell),
  unique (source, source_id)
);
create index pois_cell_idx on pois (cell);
create index pois_geom_gix on pois using gist (geom);

create table stop_points (
  id uuid primary key,
  kind text not null check (kind in ('JALAN_LINGKUNGAN','LOKBIN','LOKSEM','TITIK_MITRA')),
  label text not null,
  geom geography(Point,4326) not null,
  cell bigint not null references h3_cells(cell),
  osm_way_id bigint,
  sheltered boolean not null default false,
  capacity smallint,
  source text not null check (source in ('OSM','ADMIN')),
  active boolean not null default true
);
create index stop_points_cell_idx on stop_points (cell) where active;
create index stop_points_geom_gix on stop_points using gist (geom);

create table partner_spots (
  stop_point_id uuid primary key references stop_points(id) on delete cascade,
  owner_name text not null,
  contact text,
  open_from time,
  open_to time,
  fee_per_day integer,
  note text
);

create table zones (
  id uuid primary key,
  kind text not null check (kind in ('LARANGAN','KORIDOR_PENERTIBAN','LAPORAN_BERTUAN')),
  name text not null,
  geom geography(Geometry,4326) not null,
  buffer_m integer not null default 0,
  valid_from timestamptz not null default now(),
  valid_to timestamptz,
  status text not null check (status in ('ACTIVE','PENDING','REJECTED')),
  source text not null check (source in ('OSM','ADMIN','REPORT')),
  created_by uuid references app_users(id),
  note text,
  created_at timestamptz not null default now()
);
create index zones_geom_gix on zones using gist (geom);

create table events (
  id uuid primary key,
  name text not null,
  center geography(Point,4326) not null,
  radius_m integer not null check (radius_m between 50 and 3000),
  starts_at timestamptz not null,
  ends_at timestamptz not null,
  demand_multiplier real not null check (demand_multiplier between 0 and 3),
  created_by uuid references app_users(id)
);

create table holidays (
  day date primary key,
  name text not null,
  kind text not null check (kind in ('LIBUR','RAMADAN'))
);

create table model_versions (
  id text primary key,
  params jsonb not null,
  data_version text not null,
  created_at timestamptz not null default now()
);

create table cell_base_score (
  model_version text not null references model_versions(id),
  product text not null,
  day_type text not null check (day_type in ('WEEKDAY','SATURDAY','SUNDAY','HOLIDAY','RAMADAN')),
  hour smallint not null check (hour between 0 and 23),
  cell bigint not null,
  demand real not null,
  competitors real not null,
  top_components jsonb not null,
  primary key (model_version, product, day_type, hour, cell)
);

create table weather_hourly (
  grid_key text not null,
  hour_at timestamptz not null,
  precip_mm real,
  precip_prob smallint,
  temp_c real,
  fetched_at timestamptz not null,
  primary key (grid_key, hour_at)
);

create table daily_plans (
  id uuid primary key,
  vendor_id uuid not null references vendors(id) on delete cascade,
  plan_date date not null,
  version integer not null,
  status text not null check (status in ('ACTIVE','SUPERSEDED','DAY_OFF','SOLD_OUT','CANCELLED')),
  model_version text not null,
  change_reason text,
  generated_at timestamptz not null,
  unique (vendor_id, plan_date, version)
);
create unique index daily_plans_one_active on daily_plans (vendor_id, plan_date) where status = 'ACTIVE';

create table plan_stops (
  id uuid primary key,
  plan_id uuid not null references daily_plans(id) on delete cascade,
  route text not null check (route in ('MAIN','BACKUP')),
  seq smallint not null,
  stop_point_id uuid not null references stop_points(id),
  cell bigint not null,
  starts_at timestamptz not null,
  ends_at timestamptz not null,
  score real not null,
  components jsonb not null,
  reasons text[] not null,
  confidence text not null check (confidence in ('PERKIRAAN','DIDUKUNG_LAPORAN')),
  is_trial boolean not null default false,
  unique (plan_id, route, seq)
);

create view v_occupancy as
select p.plan_date, s.cell, v.product,
       extract(hour from s.starts_at at time zone 'Asia/Jakarta')::smallint as hour,
       count(*) as vendors
from plan_stops s
join daily_plans p on p.id = s.plan_id and p.status = 'ACTIVE'
join vendors v on v.id = p.vendor_id
where s.route = 'MAIN'
group by 1, 2, 3, 4;

create table reports (
  id uuid primary key,
  vendor_id uuid references vendors(id) on delete set null,
  plan_stop_id uuid references plan_stops(id) on delete set null,
  cell bigint not null,
  product text not null,
  hour smallint not null,
  day_type text not null,
  value smallint not null check (value in (-1, 0, 1)),
  relative_value real not null,
  weight real not null,
  source text not null check (source in ('WHATSAPP','WEB','COMPANION','SIMULATOR','INTERVIEW')),
  flagged boolean not null default false,
  created_at timestamptz not null default now(),
  unique (vendor_id, plan_stop_id)
);

create table cell_quality (
  cell bigint not null,
  product text not null,
  hour_bucket text not null check (hour_bucket in ('PAGI','SIANG','SORE','MALAM')),
  day_class text not null check (day_class in ('WEEKDAY','WEEKEND')),
  n integer not null,
  mean_relative real not null,
  updated_at timestamptz not null,
  primary key (cell, product, hour_bucket, day_class)
);

create table conversations (
  id uuid primary key,
  channel text not null check (channel in ('WHATSAPP','SIMULATOR')),
  external_id text not null,
  vendor_id uuid references vendors(id) on delete set null,
  state text not null,
  context jsonb not null default '{}',
  last_inbound_at timestamptz,
  unique (channel, external_id)
);

create table messages (
  id uuid primary key,
  conversation_id uuid not null references conversations(id) on delete cascade,
  direction text not null check (direction in ('IN','OUT')),
  provider_message_id text unique,
  kind text not null,
  body jsonb not null,
  status text not null,
  error text,
  created_at timestamptz not null default now()
);

create table outbox_jobs (
  id uuid primary key,
  kind text not null check (kind in ('SEND_TEMPLATE','SEND_SESSION','ASK_REPORT','GENERATE_AUDIO','REPLAN')),
  payload jsonb not null,
  run_at timestamptz not null,
  status text not null check (status in ('PENDING','RUNNING','DONE','FAILED','CANCELLED')),
  attempts smallint not null default 0,
  locked_until timestamptz,
  last_error text,
  dedupe_key text unique,
  created_at timestamptz not null default now()
);
create index outbox_due_idx on outbox_jobs (run_at) where status = 'PENDING';

create table audio_assets (
  id uuid primary key,
  plan_id uuid not null references daily_plans(id) on delete cascade,
  path text not null,
  duration_ms integer not null,
  provider_media_id text,
  created_at timestamptz not null default now(),
  expires_at timestamptz not null
);

create table voice_intakes (
  id uuid primary key,
  conversation_id uuid not null references conversations(id) on delete cascade,
  transcript text,
  extracted jsonb,
  status text not null check (status in ('TRANSCRIBED','CONFIRMED','REJECTED','FAILED')),
  created_at timestamptz not null default now()
);

create table sim_sessions (
  id uuid primary key,
  token_hash bytea not null unique,
  vendor_id uuid not null references vendors(id) on delete cascade,
  sim_clock timestamptz not null,
  expires_at timestamptz not null,
  created_at timestamptz not null default now()
);

create table interview_records (
  id uuid primary key,
  interviewed_on date not null,
  respondent_code text not null,
  product text not null,
  vehicle text not null,
  age_group text not null,
  spot geography(Point,4326) not null,
  cell bigint not null,
  hour_from smallint not null,
  hour_to smallint not null,
  label text not null check (label in ('RAMAI','BIASA','SEPI','DIHINDARI')),
  reason text
);

create table eval_runs (
  id uuid primary key,
  model_version text not null,
  metrics jsonb not null,
  created_at timestamptz not null default now()
);

create table audit_logs (
  id bigserial primary key,
  actor_id uuid,
  action text not null,
  entity text not null,
  entity_id text,
  meta jsonb,
  at timestamptz not null default now()
);
```

**Migrasi `V3__passkeys.sql`.** Membuat tabel `user_entities` dan `user_credentials` persis sesuai DDL PostgreSQL yang dipakai `JdbcPublicKeyCredentialUserEntityRepository` dan `JdbcUserCredentialRepository` pada versi Spring Security yang terpasang. Kolomnya diambil dari jar atau dokumentasi resmi versi itu, tidak ditebak. Nama pengguna WebAuthn adalah `app_users.id` dalam bentuk teks, bukan email atau nomor HP. Ditambah satu kolom di tabel milik sendiri:

```sql
alter table app_users add column passkey_required boolean not null default false;
```

`passkey_required` menjadi `true` saat admin atau superadmin mendaftarkan passkey pertama. Menghapus passkey terakhir seorang admin hanya bisa lewat superadmin dan mengembalikan nilainya ke `false`.

**Migrasi `V4__report_reasons_visits_analysis.sql`.** Alasan laporan, riwayat kunjungan, hasil harian, dan analisis. Migrasi ini juga menambah `ASK_DAY_OUTCOME` ke daftar jenis `outbox_jobs`.

```sql
alter table reports
  add column reason text check (reason in ('SEPI_ORANG','BANYAK_SAINGAN','HUJAN','DILARANG_ATAU_PUNGUTAN','TIDAK_SAMPAI','LAINNYA')),
  add column note text check (char_length(note) <= 280),
  add column reason_at timestamptz,
  add column counts_for_quality boolean not null default true;

create table stop_visits (
  id uuid primary key,
  vendor_id uuid references vendors(id) on delete set null,
  plan_stop_id uuid references plan_stops(id) on delete set null,
  visit_date date not null,
  cell bigint not null,
  product text not null,
  status text not null check (status in ('DIDATANGI','TIDAK_DIDATANGI','TIDAK_DIKETAHUI','DI_LUAR_JADWAL')),
  evidence text not null check (evidence in ('LAPORAN','LOKASI','ALASAN_TIDAK_SAMPAI','TANPA_KABAR')),
  report_id uuid references reports(id) on delete set null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create unique index stop_visits_planned on stop_visits (vendor_id, plan_stop_id) where plan_stop_id is not null;
create index stop_visits_vendor_date on stop_visits (vendor_id, visit_date desc);

create table day_outcomes (
  vendor_id uuid not null references vendors(id) on delete cascade,
  day date not null,
  outcome text not null check (outcome in ('LEBIH_LAKU','SAMA','KURANG_LAKU')),
  source text not null check (source in ('WHATSAPP','WEB','COMPANION','SIMULATOR')),
  created_at timestamptz not null default now(),
  primary key (vendor_id, day)
);

create table competition_feedback (
  cell bigint not null,
  product text not null,
  hour_bucket text not null check (hour_bucket in ('PAGI','SIANG','SORE','MALAM')),
  n integer not null,
  updated_at timestamptz not null,
  primary key (cell, product, hour_bucket)
);

create table analysis_actions (
  id uuid primary key,
  stop_point_id uuid not null references stop_points(id) on delete cascade,
  product text,
  action text not null check (action in ('TURUNKAN_PRIORITAS','TANDAI_SAINGAN','USULKAN_ZONA','ABAIKAN')),
  note text check (char_length(note) <= 280),
  actor_id uuid not null references app_users(id),
  created_at timestamptz not null default now(),
  revoked_at timestamptz
);

create table analysis_reports (
  id uuid primary key,
  period_start date not null,
  period_end date not null,
  model_version text not null,
  summary jsonb not null,
  missed_stops jsonb not null,
  created_at timestamptz not null default now(),
  unique (period_start, period_end, model_version)
);
```

**Masa simpan:** audio 7 hari (`expires_at`), rekaman suara masuk dihapus segera setelah transkripsi, pesan WhatsApp 90 hari, laporan, riwayat kunjungan, dan hasil harian 12 bulan lalu dianonimkan; snapshot analisis tidak memuat identitas pedagang, sesi simulator 2 jam. Pekerjaan `RetentionJob` berjalan setiap pukul 03.00.

## 13. Spesifikasi API REST

Kontrak ini menjadi titik temu rencana backend dan frontend. Kontrak v0 (bentuk respons dengan data contoh) terbit Sabtu 21 November malam, dan kontrak v1 dibekukan Senin 23 November malam; perubahan setelah itu harus menaikkan versi dan memberi tahu kedua sisi.

**Autentikasi dan CSRF.** Sesi memakai cookie `MANGKAL_SESSION` (HttpOnly, Secure, SameSite=Lax) yang disimpan Spring Session JDBC. CSRF memakai `CookieCsrfTokenRepository`: frontend membaca cookie `XSRF-TOKEN` dan mengirim header `X-XSRF-TOKEN` di setiap `POST`, `PATCH`, dan `DELETE`.

| ID | Metode dan jalur | Peran | Fungsi |
| --- | --- | --- | --- |
| API-01 | `POST /api/v1/auth/register` | Publik | Daftar pendamping |
| API-02 | `POST /api/v1/auth/login` | Publik | Login pendamping atau admin |
| API-03 | `POST /api/v1/auth/logout` | Semua | Keluar |
| API-04 | `GET /api/v1/auth/me` | Semua | Profil sesi dan peran |
| API-05 | `POST /api/v1/auth/link/consume` | Publik | Tukar token tautan masuk menjadi sesi pedagang |
| API-06 | `POST /webauthn/register/options`, `POST /webauthn/register` | Semua yang sudah masuk | Daftarkan passkey baru (endpoint bawaan Spring Security, tidak muncul di OpenAPI) |
| API-07 | `POST /webauthn/authenticate/options`, `POST /login/webauthn` | Publik | Masuk dengan passkey (endpoint bawaan Spring Security, tidak muncul di OpenAPI) |
| API-08 | `GET /api/v1/auth/passkeys`, `PATCH`, `DELETE /api/v1/auth/passkeys/{id}` | Semua yang sudah masuk | Daftar passkey milik sendiri (label, dibuat, terakhir dipakai), ganti label, hapus |
| API-10 | `GET /api/v1/me/plan?date=` | Pedagang | Jadwal aktif (default hari ini) |
| API-11 | `GET /api/v1/me/plan/audio` | Pedagang | URL audio jadwal yang ditandatangani |
| API-12 | `POST /api/v1/me/reports`, `PATCH /api/v1/me/reports/{id}` | Pedagang | Laporan Ramai, Biasa, Sepi untuk satu titik; alasan dan catatan ditambahkan lewat `PATCH` paling lambat 24 jam setelah laporan |
| API-13 | `POST /api/v1/me/day-off` | Pedagang | Libur hari ini |
| API-14 | `POST /api/v1/me/sold-out` | Pedagang | Dagangan habis |
| API-15 | `GET`, `PATCH /api/v1/me/settings` | Pedagang | Jam kerja, pengingat, titik coba |
| API-16 | `POST /api/v1/me/flags` | Pedagang | Laporkan titik dilarang atau ada pungutan |
| API-17 | `DELETE /api/v1/me` | Pedagang | Cabut persetujuan dan hapus data |
| API-18 | `GET /api/v1/me/history?days=14` | Pedagang | Riwayat kunjungan: tanggal, tempat, status, hasil, alasan, hasil harian |
| API-19 | `POST /api/v1/me/visits`, `PUT /api/v1/me/days/{date}/outcome` | Pedagang | Catat "Saya jualan di sini" (lokasi diubah ke sel H3 di server lalu dibuang) dan hasil akhir hari |
| API-20 | `GET`, `POST /api/v1/companion/vendors` | Pendamping | Daftar dan daftarkan pedagang |
| API-21 | `GET`, `PATCH`, `DELETE /api/v1/companion/vendors/{id}` | Pendamping | Detail, ubah, hapus |
| API-22 | `GET /api/v1/companion/vendors/{id}/plan?date=` | Pendamping | Jadwal pedagang dampingan |
| API-23 | `POST /api/v1/companion/vendors/{id}/login-link` | Pendamping | Buat tautan masuk, kirim lewat WhatsApp bila ada nomor, kembalikan URL dan QR SVG |
| API-24 | `GET /api/v1/companion/vendors/{id}/history?days=30` | Pendamping | Riwayat kunjungan pedagang dampingan |
| API-25 | `DELETE /api/v1/companion/vendors/{id}/passkeys` | Pendamping | Cabut semua passkey pedagang dampingan dan akhiri semua sesinya |
| API-30 | `GET /api/v1/map/meta` | Publik | Jenis dagangan, jenis hari, batas wilayah, versi model, atribusi |
| API-31 | `GET /api/v1/map/heat?product=&dayType=&hour=` | Publik | Skor 0 sampai 100 per sel |
| API-32 | `GET /api/v1/map/cells/{cell}?product=&dayType=&hour=` | Publik | Penjelasan skor satu sel |
| API-33 | `GET /api/v1/map/zones?bbox=` | Publik | Zona larangan dan koridor aktif (tanpa laporan yang belum diverifikasi) |
| API-40 | `POST /api/v1/sim/sessions` | Publik | Mulai sesi simulator dengan pedagang demo |
| API-41 | `POST /api/v1/sim/sessions/{id}/inputs` | Sesi simulator | Kirim ketukan tombol, lokasi, teks, atau contoh suara |
| API-42 | `POST /api/v1/sim/sessions/{id}/clock` | Sesi simulator | Majukan jam simulasi ke `05:00`, `NEXT_MOVE`, atau `STOP_END` |
| API-43 | `GET /api/v1/sim/sessions/{id}` | Sesi simulator | Transkrip percakapan |
| API-44 | `POST /api/v1/sim/sessions/{id}/web-login` | Sesi simulator | Buka mode lansia sebagai pedagang demo |
| API-50 | `GET`, `POST`, `PATCH`, `DELETE /api/v1/admin/zones`, `POST /api/v1/admin/zones/import` | Admin | Zona larangan dan koridor, termasuk impor GeoJSON |
| API-51 | `/api/v1/admin/events` (CRUD) | Admin | Acara |
| API-52 | `/api/v1/admin/stop-points` dan `/api/v1/admin/partners` (CRUD) | Admin | Titik singgah dan titik mitra |
| API-53 | `GET /api/v1/admin/moderation`, `POST /api/v1/admin/moderation/{id}/approve`, `.../reject` | Admin | Moderasi laporan titik bertuan dan laporan yang ditandai |
| API-54 | `POST /api/v1/admin/replan` | Admin | Buat ulang jadwal per pedagang, wilayah, atau semua |
| API-55 | `GET /api/v1/admin/metrics` | Admin | Angka dasbor |
| API-56 | `POST /api/v1/admin/evaluation/interviews`, `POST /api/v1/admin/evaluation/run` | Admin | Unggah CSV wawancara, jalankan evaluasi |
| API-57 | `/api/v1/admin/users` (CRUD), `DELETE /api/v1/admin/users/{id}/passkeys` | Superadmin | Akun admin dan pemulihan passkey admin (tercatat di audit) |
| API-58 | `GET /api/v1/admin/analysis?from=&to=&product=&area=`, `GET /api/v1/admin/analysis/reports`, `GET /api/v1/admin/analysis/reports/{id}.csv`, `POST /api/v1/admin/analysis/run` | Admin | Laporan analisis langsung, daftar snapshot, unduh CSV, buat snapshot |
| API-59 | `GET`, `POST /api/v1/admin/analysis/actions`, `DELETE /api/v1/admin/analysis/actions/{id}` | Admin | Tindak lanjut titik meleset |
| API-60 | `GET /webhooks/whatsapp` | Meta | Verifikasi `hub.verify_token` |
| API-61 | `POST /webhooks/whatsapp` | Meta | Pesan masuk dan status pengiriman |
| API-62 | `GET /media/audio/{id}.ogg?exp=&sig=` | Bertanda tangan | Audio jadwal, berlaku 1 jam |
| API-63 | `GET /actuator/health` | Publik | Kesehatan aplikasi |

**Contoh `GET /api/v1/me/plan`**

```json
{
  "planId": "01936b2e-8c1f-7a3e-9d10-3f2b5c7a9e01",
  "date": "2026-11-25",
  "version": 2,
  "status": "ACTIVE",
  "changeReason": "hujan diperkirakan di titik kedua",
  "audioAvailable": true,
  "stops": [
    {
      "id": "01936b2e-8c1f-7a3e-9d10-3f2b5c7a9e02",
      "seq": 1,
      "label": "depan SD Tebet Barat 01",
      "lat": -6.2321,
      "lng": 106.8497,
      "start": "06:00",
      "end": "08:00",
      "reasons": ["dekat sekolah saat jam masuk", "hanya 1 pedagang kopi lain di sekitar"],
      "confidence": "PERKIRAAN",
      "isTrial": false,
      "reported": null,
      "mapsUrl": "https://www.google.com/maps/dir/?api=1&destination=-6.2321,106.8497"
    }
  ],
  "backupFirstStop": { "label": "ujung Gang Mawar dekat masjid", "lat": -6.2335, "lng": 106.8511 }
}
```

**Contoh `GET /api/v1/map/heat`** (sel sebagai string heksadesimal H3 supaya langsung dipakai `h3-js`)

```json
{
  "modelVersion": "2026-11-22.1",
  "product": "KOPI",
  "dayType": "WEEKDAY",
  "hour": 12,
  "cells": [ { "cell": "89618925a4bffff", "score": 82 }, { "cell": "89618925a43ffff", "score": 41 } ]
}
```

**Contoh `POST /api/v1/sim/sessions/{id}/inputs`**

```json
{ "type": "BUTTON", "payload": "LISTEN" }
```

Respons berisi pesan baru dari bot dengan bentuk yang sama untuk semua kanal:

```json
{
  "simClock": "2026-11-25T05:00:00+07:00",
  "messages": [
    { "kind": "AUDIO", "url": "/media/audio/0193...ogg?exp=...&sig=...", "durationMs": 21000 },
    { "kind": "TEXT", "text": "Kalau mau dengar lagi, tekan Dengarkan." },
    { "kind": "BUTTONS", "text": "", "buttons": [ { "id": "LISTEN", "title": "Dengarkan" } ] }
  ]
}
```

**Format galat** (RFC 9457, `application/problem+json`):

```json
{ "type": "https://mangkal.id/errors/validation", "title": "Data tidak valid", "status": 422, "code": "VALIDATION_FAILED", "errors": [ { "field": "workStart", "message": "Jam mulai harus sebelum jam selesai" } ] }
```

Kode galat tetap: `VALIDATION_FAILED`, `UNAUTHENTICATED`, `FORBIDDEN`, `NOT_FOUND`, `CONFLICT`, `RATE_LIMITED`, `LINK_EXPIRED`, `OUTSIDE_SERVICE_AREA`, `NO_FEASIBLE_PLAN`, `UPSTREAM_UNAVAILABLE`, `PASSKEY_REQUIRED`, `REASON_WINDOW_CLOSED`.

`GET /api/v1/auth/me` (API-04) juga mengembalikan `hasPasskey` dan `passkeyRequired` supaya frontend tahu kapan menawarkan passkey dan kapan menyembunyikan login kata sandi. Endpoint passkey bawaan Spring Security memakai cookie sesi dan header CSRF yang sama dengan `/api/v1`.

## 14. Mesin skor

Skor satu sel untuk satu jenis dagangan pada satu jam adalah permintaan dari tempat ramai sekitar, dibagi persaingan sejenis dan okupansi pengguna Mangkal, lalu dikali kondisi hari itu dan kualitas dari laporan. Semua rumus hidup di paket murni `scoring` dan diuji tanpa Spring.

**Rumus**

```latex
D_p(c,h) = \sum_{j \,:\, d(c,j) \le 600\,m} w_{k(j),p} \; T_{k(j)}(\tau, h) \; e^{-d(c,j)/R}
```

```latex
C_p(c,h) = \sum_{j \,:\, competes(j)=p,\; d(c,j) \le 300\,m} e^{-d(c,j)/150} \; O_j(h)
```

```latex
S_p(c,h) = \frac{A \, D_p(c,h)}{A + C_p(c,h) + P_p(c,h)} \; M_{cuaca}(c,h) \; M_{acara}(c,h) \; (1 + \beta \, \hat{q}_{c,p,h})
```

```latex
\hat{q}_{c,p,h} = \frac{n \, \bar{r}}{n + \kappa}
```

- `k(j)` adalah kategori internal POI, `τ` jenis hari, `d` jarak dari pusat sel ke POI dalam meter.
- `O_j(h)` bernilai 1 bila pesaing biasanya buka di jam itu (default 07.00 sampai 21.00), 0 bila tidak.
- `P_p(c,h)` adalah jumlah pengguna Mangkal dengan dagangan sama di sel itu pada jam itu (bobot 1) ditambah di sel tetangga (bobot 0,5), diambil dari `v_occupancy`.
- `r̄` adalah rata-rata laporan relatif (laporan dikurangi kebiasaan pedagang pelapor) dalam ember jam dan kelas hari yang sama. Prior-nya 0, artinya "model sudah benar".

**Parameter awal** (`model/params.yml`, setiap perubahan membuat `model_versions` baru)

| Parameter | Nilai | Catatan |
| --- | --- | --- |
| `R` | 200 m | Jarak orang mau berjalan ke gerobak; asumsi, dikalibrasi dari wawancara |
| Radius permintaan | 600 m | Sekitar dua cincin sel resolusi 9 |
| Radius pesaing | 300 m, peluruhan 150 m | Hanya pesaing sejenis |
| `A` | 1,0 | Daya tarik pedagang sendiri |
| `β` | 0,5 | Pengaruh maksimal laporan: skor naik atau turun hingga 50% |
| `κ` | 5 | Jumlah laporan yang setara dengan keyakinan pada model |
| Batas bobot laporan | 3 per pedagang per sel per minggu | Laporan keempat dan seterusnya berbobot 0 |
| Ambang pencilan | Selisih dengan median sel lebih dari 1,5 saat n minimal 5 | Ditandai `flagged`, bobot 0 |
| Pengali hujan | 0,55 bila peluang hujan 60% atau lebih atau curah 1 mm/jam atau lebih; 0,85 bila peluang 30 sampai 59% | Titik `sheltered` memakai 0,9 dan 1,0 |

**Kategori internal POI** dipetakan dari kategori Foursquare, Overture, dan tag OSM di `data/prep/category_map.csv`: `KANTOR`, `SEKOLAH`, `KAMPUS`, `KOS`, `PERMUKIMAN`, `TAMAN`, `PASAR`, `TRANSIT`, `IBADAH`, `RUMAH_SAKIT`, `OLAHRAGA`, `MAL_MINIMARKET`. POI yang menjual dagangan sejenis (kedai kopi, warung makan, penjual minuman) mendapat `competes_with`.

**Profil jam awal** `T` (`model/time-profiles.yml`, bobot 0 sampai 1, di luar jendela bernilai 0,05)

| Kategori | Hari kerja | Sabtu | Minggu dan libur |
| --- | --- | --- | --- |
| KANTOR | 07-08: 0,5; 11-13: 1,0; 16-18: 0,7 | 09-15: 0,2 | 0,05 |
| SEKOLAH | 06-07: 0,9; 09-10: 0,6; 12-14: 1,0 | 06-07: 0,4; 11-12: 0,5 | 0 |
| KAMPUS | 09-17: 0,6; 12-13: 1,0; 18-20: 0,5 | 09-15: 0,3 | 0,1 |
| KOS | 06-08: 0,5; 18-22: 1,0 | 08-11: 0,6; 18-22: 1,0 | 08-11: 0,6; 18-22: 1,0 |
| PERMUKIMAN | 06-08: 0,6; 16-20: 0,8 | 07-10: 0,7; 16-20: 0,8 | 06-10: 0,8; 16-20: 0,8 |
| TAMAN | 06-08: 0,4; 16-18: 0,5 | 06-10: 0,8; 16-18: 0,7 | 06-10: 1,0; 15-18: 0,8 |
| PASAR | 05-09: 1,0; 09-12: 0,6 | sama | sama |
| TRANSIT | 06-09: 1,0; 16-19: 1,0 | 08-18: 0,4 | 08-18: 0,3 |
| IBADAH | Jumat 11-13: 1,0; 18-19: 0,4 | 18-19: 0,4 | Minggu 07-11: 0,8 |
| RUMAH\_SAKIT | 08-14: 0,8; 16-20: 0,6 | 08-14: 0,6 | 08-14: 0,5 |
| OLAHRAGA | 16-20: 0,8 | 06-10: 0,8; 15-20: 0,8 | 06-10: 1,0 |
| MAL\_MINIMARKET | 10-21: 0,5 | 10-21: 0,7 | 10-21: 0,8 |

Profil `RAMADAN`: sahur 02-04 (KOS, PERMUKIMAN 0,6), ngabuburit 15-18 (TAMAN, PERMUKIMAN, KOS 1,0), selepas tarawih 20-22 (0,6); jam makan siang semua kategori 0,1.

**Kecocokan dagangan dengan kategori** `w` (`model/product-affinity.yml`)

| Dagangan | KANTOR | SEKOLAH | KAMPUS | KOS | PERMUKIMAN | TAMAN | PASAR | TRANSIT | IBADAH | RUMAH\_SAKIT | OLAHRAGA | MAL\_MINIMARKET |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| KOPI | 1,0 | 0,1 | 0,8 | 0,5 | 0,3 | 0,5 | 0,4 | 0,9 | 0,2 | 0,6 | 0,3 | 0,3 |
| MINUMAN | 0,6 | 0,8 | 0,8 | 0,5 | 0,4 | 0,9 | 0,5 | 0,6 | 0,4 | 0,4 | 1,0 | 0,4 |
| JAJANAN | 0,3 | 1,0 | 0,5 | 0,5 | 0,7 | 0,8 | 0,5 | 0,4 | 0,6 | 0,4 | 0,5 | 0,2 |
| MAKANAN\_BERAT | 0,9 | 0,3 | 0,8 | 1,0 | 0,8 | 0,4 | 0,5 | 0,5 | 0,4 | 0,7 | 0,4 | 0,2 |
| BUAH | 0,6 | 0,4 | 0,5 | 0,6 | 0,9 | 0,5 | 0,3 | 0,4 | 0,3 | 0,7 | 0,5 | 0,2 |
| LAINNYA | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 | 0,5 |

Nilai awal ini heuristik dan wajib diperbarui dari hasil wawancara 22 November sebelum `model_versions` pertama yang dipakai uji coba.

**`BaseScoreJob`** menghitung `D` dan `C` untuk semua kombinasi sel, dagangan, jenis hari, dan jam lalu menyimpannya di `cell_base_score` beserta tiga komponen terbesar. Sekitar 1.300 sel x 6 dagangan x 5 jenis hari x 24 jam = 936.000 baris, ditulis dengan `COPY` dalam satu transaksi per versi model. `P`, cuaca, acara, dan laporan diterapkan saat jadwal dibuat atau saat peta diminta.

**Skor peta** `GET /map/heat` = persentil skor sel di antara semua sel layanan untuk dagangan, jenis hari, dan jam yang sama, dibulatkan ke 0 sampai 100.

**Label kepercayaan:** `DIDUKUNG_LAPORAN` bila `n` minimal 5 di ember jam itu dan `poi_count` sel minimal 3; selain itu `PERKIRAAN`.

**Umpan balik dari alasan laporan.** Kualitas sel (`cell_quality`) dihitung ulang hanya dari laporan dengan `counts_for_quality = true`. Saat alasan masuk setelah laporan, nilai itu diperbarui lalu kualitas sel untuk kunci yang sama dihitung ulang.

| Alasan | Dihitung ke kualitas sel | Efek lain |
| --- | --- | --- |
| Tanpa alasan, `SEPI_ORANG`, `LAINNYA` | Ya | Tidak ada |
| `BANYAK_SAINGAN` | Ya | `competition_feedback.n` (laporan 28 hari terakhir, dihitung ulang tiap malam) menambah pesaing sejenis sebesar `min(n, 3) x 0,5` di `CompetitionModel` |
| `HUJAN` | Tidak | Dipakai untuk mengkalibrasi pengali cuaca |
| `DILARANG_ATAU_PUNGUTAN` | Tidak | Berlanjut ke alur laporan titik bertuan (FR-39) |
| `TIDAK_SAMPAI` | Tidak | Kunjungan `TIDAK_DIDATANGI`; dibandingkan dengan waktu tempuh di analisis |

**Status kunjungan** (`stop_visits`): laporan apa pun tanpa alasan `TIDAK_SAMPAI` berarti `DIDATANGI` dengan bukti `LAPORAN`; alasan `TIDAK_SAMPAI` berarti `TIDAK_DIDATANGI`; "Saya jualan di sini" berarti `DI_LUAR_JADWAL` dengan bukti `LOKASI` dan hanya sel H3 yang disimpan; `VisitCloseJob` pukul 23.30 menandai titik hari itu yang belum punya catatan sebagai `TIDAK_DIKETAHUI` dengan bukti `TANPA_KABAR`.

**Tindak lanjut admin** (`analysis_actions` yang belum dicabut) dibaca saat jadwal dibuat: `TURUNKAN_PRIORITAS` mengalikan skor titik dengan `action_penalty` (0,7), `TANDAI_SAINGAN` menambah 2 pesaing sejenis di titik itu, `USULKAN_ZONA` membuat zona `LAPORAN_BERTUAN` berstatus `PENDING`, dan `ABAIKAN` menyembunyikan titik dari daftar meleset selama 4 minggu. Semua angka ini ada di `model/params.yml`.

**`AnalysisJob`** berjalan setiap Senin 03.30 untuk minggu sebelumnya dan bisa dipicu admin. Kalibrasi dihitung per desil persentil skor (proporsi Ramai, Biasa, Sepi di tiap desil); titik meleset memakai definisi FR-57; hasilnya disimpan di `analysis_reports` dan diekspor ke CSV tanpa nama atau nomor pedagang.

**Penjelasan sel** (`GET /map/cells/{cell}`) mengembalikan `D`, `C`, `P`, pengali, `q̂` beserta `n`, tiga POI penyumbang terbesar (kategori, jarak, kontribusi), daftar pesaing sejenis dalam 300 m, label kepercayaan, dan kalimat alasan dari templat di bagian 9.

## 15. Perencana rute

Untuk satu pedagang, perencana memilih urutan titik dan jam yang memaksimalkan total skor dalam jam kerja, dengan memperhitungkan waktu tempuh, lama singgah minimal, dan biaya pindah. Ini orienteering problem dengan jendela waktu, diselesaikan dengan dynamic programming di paket murni `planner`.

**Masukan**

| Masukan | Nilai |
| --- | --- |
| Jam kerja | `work_start` sampai `work_end`, dibagi slot 30 menit (maksimal 24 slot) |
| Jangkauan dari rumah | Gerobak 1 km, sepeda 3 km, motor 6 km |
| Titik maksimal per hari | Gerobak 2, sepeda 3, motor 4 |
| Singgah minimal | 60 menit (2 slot) |
| Biaya pindah `λ` | 15% dari rata-rata nilai satu slot kandidat terbaik |
| Kandidat | 30 sel terbaik dalam jangkauan, satu titik singgah per sel |

**Pembentukan kandidat**

1. Ambil `stop_points` aktif dalam jangkauan dengan `ST_DWithin(home, geom, radius)`.
2. Buang titik yang berada dalam zona `LARANGAN` atau `KORIDOR_PENERTIBAN` aktif, atau dalam 100 m dari `LAPORAN_BERTUAN` berstatus `PENDING`.
3. Per sel, pilih satu titik singgah: titik mitra lebih dulu, lalu yang paling dekat ke pusat permintaan sel, dengan kapasitas yang belum penuh menurut okupansi.
4. Urutkan sel menurut skor maksimal per jam dalam jam kerja, lalu ambil 30 teratas.

**Waktu tempuh.** `TravelTimeService` menghitung matriks waktu tempuh (rumah dan 30 kandidat) dengan GraphHopper, dibulatkan ke atas ke slot 30 menit, dan di-cache di memori per hari. Profil:

| Profil | Dasar | Aturan |
| --- | --- | --- |
| `gerobak` | foot | Kecepatan 3 km/jam; jalan `MOTORWAY`, `TRUNK`, `PRIMARY` prioritas 0; `SECONDARY` 0,3 |
| `sepeda` | bike | Kecepatan 10 km/jam; `MOTORWAY`, `TRUNK` prioritas 0; `PRIMARY` 0,5 |
| `motor` | car | Kecepatan dikali 0,9; jalan tol (`toll` atau `MOTORWAY`) prioritas 0 |

Sintaks custom model berbeda antar versi GraphHopper; ikuti dokumentasi versi yang dipakai. Graf dibangun dari ekstrak OSM Jakarta Selatan ditambah penyangga 5 km, disimpan di `/data/graph`, dan hanya dibangun ulang bila berkas OSM berubah.

**Program dinamis**

```text
V[t][i][m] = nilai terbaik bila pedagang tiba di kandidat i pada slot t setelah m titik
awal      : V[ceil(tt(rumah,i))][i][0] = 0 untuk setiap i yang terjangkau sebelum slot terakhir
singgah   : untuk L >= Lmin dan t+L <= T:
            nilai = V[t][i][m] + jumlah S(i, t..t+L-1) * 0.5 jam
            akhiri: Best = max(Best, nilai)                     bila m+1 <= maxStops
            pindah: untuk j != i, t2 = t+L+ceil(tt(i,j)):
                    V[t2][j][m+1] = max(V[t2][j][m+1], nilai - lambda)
hasil     : rute dengan Best tertinggi, direkonstruksi dari pointer
```

Kompleksitas sekitar 24 slot x 30 kandidat x 4 titik x 24 lama singgah x 30 tujuan, sekitar 2 juta langkah, di bawah 100 ms per pedagang.

**Rute cadangan.** Jalankan ulang tanpa sel titik pertama rute utama dan tetangga langsungnya.

**Titik coba.** Bila pedagang ikut, ganti titik bernilai terendah dengan sel `PERKIRAAN` terbaik yang belum dikunjungi pedagang itu 14 hari terakhir, asalkan total nilai turun tidak lebih dari 15%. Tandai `isTrial`.

**Keadilan antarpedagang.** Urutan pembuatan jadwal tiap hari diurutkan dengan `hash(vendor_id, tanggal)`. Setiap jadwal yang selesai langsung menambah okupansi `P` untuk pedagang berikutnya dengan dagangan sama.

**Buat ulang di tengah hari.** Titik yang sudah lewat tidak diubah. Perencanaan dimulai dari titik yang sedang berjalan pada jam sekarang. Pemicu: pembaruan cuaca setiap 2 jam dari 06.30 sampai 18.30 yang mengubah pengali lebih dari 0,2, acara atau zona baru di sekitar rute, Libur, dan Habis.

**Tanpa solusi.** Bila tidak ada kandidat sama sekali, jadwal berstatus `CANCELLED` dengan alasan `NO_FEASIBLE_PLAN`, dan pedagang menerima: "Hari ini belum ada titik yang cocok di sekitar rumah Bapak. Pakai titik biasa Bapak dulu ya."

## 16. Kanal WhatsApp, simulator, dan suara

Percakapan pedagang ditangani satu `ConversationService` yang tidak tahu sedang bicara lewat WhatsApp asli atau simulator. Perbedaan kanal hanya ada di implementasi `MessagingChannel`.

```text
interface MessagingChannel
  sendTemplate(conversation, templateName, params, headerLocation, buttonPayloads)
  sendText(conversation, text)
  sendButtons(conversation, text, buttons[max 3])
  sendAudio(conversation, audioAsset)
  sendLocation(conversation, lat, lng, label)
  requestLocation(conversation, text)

WhatsAppChannel  -> WhatsApp Cloud API (Graph API), status lewat webhook
SimulatorChannel -> simpan ke tabel messages, dikembalikan ke /api/v1/sim
```

**Mesin state percakapan**

| State | Masukan | Aksi dan state berikutnya |
| --- | --- | --- |
| `NEW` | Pesan apa pun dari nomor yang sudah didaftarkan pendamping | Kirim sapaan dan tombol Dengarkan; ke `ACTIVE` |
| `NEW` | Pesan dari nomor tak dikenal | Minta pesan suara: "Ceritakan jualan apa, pakai apa, dan dari daerah mana." ke `AWAIT_VOICE` (bila FR-22 aktif), bila tidak beri tautan pendaftaran untuk keluarga |
| `AWAIT_VOICE` | Pesan suara | Transkripsi dan ekstraksi, kirim ringkasan dengan tombol "Betul", "Ulangi", "Minta bantuan keluarga"; ke `CONFIRM_PROFILE` |
| `CONFIRM_PROFILE` | `PROFILE_OK` | Minta lokasi rumah dengan pesan permintaan lokasi; ke `AWAIT_HOME_LOCATION` |
| `AWAIT_HOME_LOCATION` | Lokasi | Buat pedagang dan persetujuan WhatsApp; konfirmasi; ke `ACTIVE` |
| `ACTIVE` | `LISTEN` | Kirim audio jadwal versi terbaru |
| `ACTIVE` | `DAY_OFF`, `SOLD_OUT` | Ubah status jadwal, batalkan pekerjaan outbox yang tersisa |
| `ACTIVE` | `REPORT:{stopId}:{1, 0, -1}` | Simpan laporan (idempoten), ucapkan terima kasih |
| `ACTIVE` | `REPORT:{stopId}:-1` | Setelah menyimpan, tanya alasan dengan tombol `REASON:{reportId}:SEPI_ORANG`, `REASON:{reportId}:BANYAK_SAINGAN`, `REASON:{reportId}:MORE` |
| `ACTIVE` | `REASON:{reportId}:MORE` | Tombol kedua: `REASON:{reportId}:HUJAN`, `REASON:{reportId}:DILARANG_ATAU_PUNGUTAN`, `REASON:{reportId}:TIDAK_SAMPAI` |
| `ACTIVE` | `REASON:{reportId}:{kode}` | Simpan alasan sekali dan paling lambat 24 jam setelah laporan, perbarui kunjungan dan kualitas sel; untuk `DILARANG_ATAU_PUNGUTAN` lanjut meminta lokasi seperti FR-39 |
| `ACTIVE` | Teks atau suara dalam 10 menit setelah pertanyaan alasan | Simpan sebagai `LAINNYA` dengan catatan maksimal 280 karakter (suara ditranskripsi bila STT aktif, rekamannya dihapus) |
| `ACTIVE` | `VISIT_HERE` | Simpan kunjungan `DI_LUAR_JADWAL` dengan sel H3 dari lokasi yang dibagikan |
| `ACTIVE` | `DAY:{date}:{LEBIH_LAKU, SAMA, KURANG_LAKU}` | Simpan hasil harian (idempoten), ucapkan terima kasih |
| `ACTIVE` | Lokasi | Tanya "Ada apa di sini?" dengan tombol "Dilarang jualan", "Ada pungutan", "Saya jualan di sini" (`VISIT_HERE`); tidak menekan apa pun berarti batal |
| `ACTIVE` | `FLAG:DILARANG`, `FLAG:PUNGUTAN` | Buat zona `LAPORAN_BERTUAN` berstatus `PENDING` |
| Semua | Teks atau suara tak dikenali | Pesan bantuan dengan tombol yang relevan |

**Penjadwal pesan** (dibuat `DailyPlanJob` di `outbox_jobs`)

| Pekerjaan | `run_at` | Syarat saat dijalankan |
| --- | --- | --- |
| `SEND_TEMPLATE` `mangkal_jadwal_pagi` | 05.00 | Jadwal masih `ACTIVE`, belum melewati batas pesan |
| `SEND_TEMPLATE` `mangkal_pengingat_pindah` | 15 menit sebelum titik ke-2 dan seterusnya | Pengingat menyala, jadwal `ACTIVE` |
| `ASK_REPORT` | Saat jam titik selesai | Jendela 24 jam terbuka; bila tertutup, lewati tanpa template |
| `GENERATE_AUDIO` | Segera setelah jadwal dibuat atau berubah | Selalu |
| `ASK_DAY_OUTCOME` | 30 menit setelah titik terakhir selesai | FR-56 aktif, jendela 24 jam terbuka, batas pesan belum tercapai, hasil hari itu belum diisi |

**Aturan webhook**

- Verifikasi `X-Hub-Signature-256` (HMAC SHA-256 atas body mentah dengan app secret) sebelum apa pun; tolak dengan 401 bila tidak cocok.
- Balas 200 secepatnya; proses pesan di virtual thread terpisah.
- Abaikan `provider_message_id` yang sudah ada (pengiriman ulang dari Meta).
- Perbarui `conversations.last_inbound_at` untuk setiap pesan masuk; pesan biasa hanya dikirim bila nilai itu kurang dari 24 jam lalu.
- Webhook status memperbarui `messages.status` (`SENT`, `DELIVERED`, `READ`, `FAILED`).
- Batas FR-25 dihitung dari pesan `OUT` yang bukan balasan atas ketukan pedagang.

**Konfigurasi.** `WA_PHONE_NUMBER_ID`, `WA_ACCESS_TOKEN` (token System User, tidak kedaluwarsa), `WA_APP_SECRET`, `WA_VERIFY_TOKEN`. Selama lomba memakai nomor tes yang hanya bisa mengirim ke 5 nomor terdaftar; nomor peserta uji coba didaftarkan di dasbor Meta.

**Simulator**

- `POST /sim/sessions` membuat pedagang demo (`is_demo = true`) dari salah satu persona: Pak Darto (kopi, sepeda, Tebet), Bu Narti (jajanan, gerobak, Tebet), atau Mas Rian (kopi, motor, Kebayoran Baru), lalu membuat jadwal untuk hari kerja berikutnya dengan mesin yang sama.
- Pekerjaan outbox milik sesi simulator diberi `payload.simSessionId` dan tidak pernah diambil worker WhatsApp. Saat jam simulasi dimajukan, pekerjaan yang jatuh tempo dijalankan langsung lewat `SimulatorChannel`.
- Sesi kedaluwarsa setelah 2 jam dan dibersihkan `RetentionJob`. Pembuatan sesi dibatasi 10 per jam per IP.
- Bila layanan TTS tidak tersedia, simulator memakai audio rekaman cadangan per persona di `/media/demo/`.

**Suara**

- **TTS:** Google Cloud Text-to-Speech, bahasa `id-ID`, keluaran langsung `OGG_OPUS` supaya bisa dikirim sebagai pesan suara WhatsApp. Naskah dari templat: sapaan, jumlah titik, tiap titik (patokan, jam dalam kata, satu alasan), penutup. Maksimal 40 detik. File diunggah ke media WhatsApp sekali, `provider_media_id` disimpan, dan dipakai ulang sampai versi jadwal berubah.
- **STT (sebaiknya):** pesan suara masuk diunduh, ditranskripsi dengan Google Speech-to-Text (Chirp) `id-ID`, lalu rekaman mentah dihapus. Ekstraksi profil memakai aturan kata kunci (jenis dagangan, kendaraan, nama kelurahan dari daftar wilayah) dan, bila kunci API tersedia, model LLM ringan (dari LLM\_BASE\_URL dan LLM\_MODEL) dengan skema JSON. Hasil selalu dikonfirmasi lewat tombol.

## 17. Pipeline data

Data disiapkan sekali dengan skrip Python di `data/prep`, hasilnya berupa CSV di `data/seed`, lalu dimuat ke PostgreSQL oleh `SeedLoader` Spring (profil `seed`) dengan `COPY`. Backend tidak pernah memanggil sumber data mentah saat berjalan.

**Alat:** Python 3.12, DuckDB dengan ekstensi spatial, `h3` (v4), `osmium-tool`, `shapely`, `pyogrio`. Semua langkah dijalankan dengan `make -C data all`.

| Langkah | Masukan | Keluaran | Aturan |
| --- | --- | --- | --- |
| 1. Wilayah layanan | Batas administrasi Jakarta Selatan dari OSM | `service_area.geojson` | Penyangga 5 km hanya untuk graf jalan |
| 2. Ekstrak OSM | Ekstrak OSM Pulau Jawa dari Geofabrik | `data/osm/jakarta.osm.pbf` | `osmium extract` dengan bbox wilayah plus penyangga; berkas tidak di-commit |
| 3. POI | Foursquare OS Places, Overture Places, OSM | `pois.csv` | Saring bbox dengan DuckDB; petakan ke kategori internal lewat `category_map.csv`; buang duplikat dengan kategori sama, jarak di bawah 30 m, dan nama mirip (prioritas OSM, lalu Overture, lalu Foursquare) |
| 4. Sel | Wilayah layanan | `cells.csv` | `h3.geo_to_cells` resolusi 9; batas dan pusat sel dalam WKT; `poi_count` |
| 5. Titik singgah | Jalan OSM `residential`, `living_street`, `unclassified`, `service` (bukan parkir) | `stop_points.csv` | Sampel tiap 60 m; harus dalam 120 m dari minimal satu POI; minimal 15 m dari jalan `trunk`, `primary`, `secondary`; maksimal 5 titik per sel; label dari POI bernama terdekat dalam 80 m, bila tidak ada pakai nama jalan |
| 6. Zona dari OSM | Jalan `trunk`, `primary`, `secondary`; halte; jembatan penyeberangan | `zones_osm.csv` | Penyangga 15 m untuk jalan, 20 m untuk halte, 10 m untuk jembatan; `kind = LARANGAN`, `source = OSM` |
| 7. Koridor penertiban | Daftar koridor yang diberitakan (misalnya lima di Jakarta Selatan pada Februari 2026) | `corridors_admin.csv` | Digambar manual sebagai garis, penyangga 25 m, `kind = KORIDOR_PENERTIBAN` |
| 8. Libur | Kalender libur nasional | `holidays.csv` | Minimal sampai 31 Desember 2026 |

**Format wawancara** `data/eval/interviews.csv`:

```csv
interviewed_on,respondent_code,product,vehicle,age_group,lat,lng,hour_from,hour_to,label,reason
2026-11-22,R01,KOPI,SEPEDA,AGE_60_PLUS,-6.2321,106.8497,6,8,RAMAI,dekat sekolah
2026-11-22,R01,KOPI,SEPEDA,AGE_60_PLUS,-6.2290,106.8540,10,12,DIHINDARI,ada pungutan
```

**Atribusi wajib** (tampil di `/tentang-data` dan README): "© OpenStreetMap contributors" (ODbL), Foursquare Open Source Places (Apache 2.0), Overture Maps Foundation (CDLA Permissive 2.0), dan data cuaca Open-Meteo (CC BY 4.0).

**Versi data.** `data_version` adalah tanggal dan hash isi `data/seed`; disimpan di `model_versions` dan di setiap jadwal.

## 18. Keamanan, RBAC, dan privasi

Target keamanan setara OWASP ASVS level 2 untuk bagian yang relevan. Aturan pelaksanaannya dirinci di `SECURITY.md`. Setiap aturan di bawah wajib diikuti saat menulis kode, dan yang bisa diuji otomatis punya test.

**Autentikasi dan sesi**

- Kata sandi di-hash dengan Argon2id (`Argon2PasswordEncoder` bawaan Spring Security); minimal 10 karakter; dicek terhadap daftar 10.000 kata sandi umum.
- Sesi di Spring Session JDBC dengan cookie `MANGKAL_SESSION` (HttpOnly, Secure, SameSite=Lax, Path=/); ID sesi diganti saat login (perlindungan session fixation); kedaluwarsa 8 jam untuk admin dan pendamping, 30 hari untuk pedagang.
- Tautan masuk dan token simulator: 32 byte dari `SecureRandom`, hanya hash SHA-256 yang disimpan, dibandingkan dengan perbandingan waktu konstan, sekali pakai.
- URL media audio ditandatangani HMAC SHA-256 dengan masa berlaku 1 jam.
- Passkey memakai `spring-security-webauthn` (Spring Security 7.1 ke atas, yang objek WebAuthn-nya sudah bisa disimpan di sesi JDBC). `rpId` adalah host `APP_BASE_URL` dan `allowedOrigins` hanya origin produksi persis; `http://localhost:5173` hanya ditambahkan di profil `dev`. Wildcard dilarang.
- Credential harus discoverable supaya masuk tanpa mengetik apa pun, verifikasi pengguna (sidik jari, wajah, atau PIN layar) diwajibkan, dan attestation tidak diminta.
- Tantangan passkey sekali pakai dan kedaluwarsa dalam 5 menit. Pendaftaran passkey hanya bisa dari sesi yang sudah masuk.
- Mencabut passkey (oleh pemilik, pendamping, atau superadmin) mengakhiri semua sesi akun itu dan tercatat di `audit_logs`.

**Matriks izin**

| Sumber daya | Publik | Pedagang | Pendamping | Admin | Superadmin |
| --- | --- | --- | --- | --- | --- |
| Peta panas dan penjelasan sel | Baca | Baca | Baca | Baca | Baca |
| Simulator | Sesi sendiri | Sesi sendiri | Sesi sendiri | Sesi sendiri | Sesi sendiri |
| Jadwal, laporan, pengaturan pedagang | Tidak | Milik sendiri | Pedagang dampingan | Semua | Semua |
| Lokasi rumah dan nomor pedagang | Tidak | Milik sendiri | Pedagang dampingan | Semua | Semua |
| Zona, koridor, acara, titik | Baca zona aktif | Baca zona aktif | Baca zona aktif | Kelola | Kelola |
| Moderasi, buat ulang jadwal, evaluasi | Tidak | Tidak | Tidak | Ya | Ya |
| Passkey | Tidak | Milik sendiri | Milik sendiri; cabut milik pedagang dampingan | Milik sendiri | Milik sendiri; reset milik admin |
| Riwayat kunjungan dan hasil harian | Tidak | Milik sendiri | Pedagang dampingan | Ya, untuk analisis | Ya |
| Laporan analisis dan tindak lanjut | Tidak | Tidak | Tidak | Ya | Ya |
| Akun admin dan parameter model | Tidak | Tidak | Tidak | Tidak | Ya |

Kepemilikan dicek di service, bukan hanya di controller: setiap kueri pedagang untuk pendamping wajib melalui `companion_links`. Setiap endpoint dengan `{id}` punya test akses lintas akun (harus 404, bukan 403, supaya keberadaan data tidak bocor).

**Aturan kode aman**

| Ancaman | Aturan |
| --- | --- |
| Injeksi SQL | Hanya parameter terikat (JPA, `JdbcClient` dengan parameter bernama); dilarang menyusun SQL dengan penggabungan string; nama kolom untuk pengurutan dari daftar putih |
| XSS | Svelte meng-escape otomatis; `{@html}` dilarang kecuali untuk SVG QR yang dibuat server; CSP `default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data: <host tile>; connect-src 'self' <host tile>; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'` |
| CSRF | Aktif untuk semua metode yang mengubah data, kecuali `/webhooks/whatsapp` yang dilindungi tanda tangan |
| Penugasan massal | Request body selalu record DTO eksplisit; tidak pernah mengikat ke entitas |
| IDOR | Kepemilikan dicek di service; test akses lintas akun wajib |
| Brute force | Rate limit (Bucket4j di memori): login 5 per menit per IP dan 20 per jam per akun; daftar 3 per jam per IP; permintaan tautan masuk 3 per jam per nomor; simulator 10 sesi per jam per IP; opsi dan verifikasi passkey 10 per menit per IP; API umum 120 per menit per sesi |
| SSRF | Semua HTTP keluar lewat satu bean `RestClient` dengan daftar putih host: `graph.facebook.com`, `api.open-meteo.com`, `texttospeech.googleapis.com`, `speech.googleapis.com`, `host dari LLM_BASE_URL`; timeout koneksi 5 detik dan baca 10 detik |
| Unggahan | GeoJSON dan CSV maksimal 2 MB, tipe konten dan struktur divalidasi, diparse secara streaming; tidak ada berkas pengguna yang disajikan kembali apa adanya |
| Webhook | Verifikasi `X-Hub-Signature-256` atas body mentah dengan perbandingan waktu konstan; idempoten berdasarkan ID pesan |
| Rahasia | Hanya dari variabel lingkungan; tidak pernah di repo, log, atau respons; `.env` dikecualikan Git |
| Log | Nomor HP disamarkan (`+62812****789`), token tidak pernah dicatat, tanpa body permintaan berisi data pribadi |
| Galat | Respons tanpa stack trace; `server.error.include-*` mati |
| Actuator | Hanya `health` yang terbuka |
| Header | HSTS (lewat Caddy), `X-Content-Type-Options: nosniff`, `Referrer-Policy: strict-origin-when-cross-origin`, `Permissions-Policy: geolocation=(self), camera=(), microphone=(), publickey-credentials-create=(self), publickey-credentials-get=(self)` |
| Dependensi | Dependabot untuk Gradle dan npm, `npm audit --audit-level=high` di CI, OWASP Dependency-Check sebelum submit |
| Container | Pengguna non-root, sistem berkas read-only kecuali `/data` dan `/tmp`, port basis data tidak dibuka ke internet |
| Audit | Semua aksi admin dicatat di `audit_logs` |

**Privasi (UU 27/2022 tentang Pelindungan Data Pribadi)**

- Persetujuan eksplisit per tujuan (`DATA_PROCESSING`, `WHATSAPP`, `PILOT_STUDY`), dicatat siapa yang memberi dan kapan; pendamping hanya boleh memberi persetujuan setelah menjelaskan ke pedagang, dan pedagang bisa mencabut sendiri.
- Data minimal: tidak menyimpan NIK, alamat lengkap, atau foto; usia hanya kelompok (`UNDER_60` atau `AGE_60_PLUS`).
- Peta publik hanya menampilkan skor agregat; okupansi pedagang tidak pernah ditampilkan per sel ke publik.
- Laporan titik bertuan tidak menyimpan identitas pihak yang memungut.
- Riwayat kunjungan hanya menyimpan sel H3 (sekitar 0,1 km²), tidak pernah koordinat mentah atau jejak GPS. Lokasi "Saya jualan di sini" hanya diambil saat pedagang menekannya. Peta publik dan CSV analisis tidak memuat nama atau nomor pedagang.
- Masa simpan mengikuti bagian 12; pencabutan persetujuan menghapus data pribadi dalam 24 jam.

## 19. Aksesibilitas, performa, dan PWA

Halaman pedagang harus cepat di HP Android kelas bawah dengan sinyal lemah, dan nyaman untuk mata dan jari lansia. Halaman `/p` sengaja tidak memuat peta interaktif: pin cukup dibuka di aplikasi peta bawaan HP.

**Aturan mode lansia (`/p`, `/p/jadwal`, `/p/atur`)**

| Aspek | Aturan |
| --- | --- |
| Ukuran teks | Isi minimal 20 px, judul 28 px; tetap terbaca saat zoom 200% |
| Tombol | Tinggi minimal 56 px, selebar layar, jarak antartombol minimal 12 px; maksimal tiga tombol aksi per layar |
| Kontras | Minimal 7:1 untuk teks utama, 4,5:1 untuk teks lain; warna selalu didampingi ikon dan kata |
| Ikon | Ikon konkret dengan label teks, tidak pernah ikon saja |
| Audio | Tombol "Dengarkan jadwal" memutar audio yang sama dengan WhatsApp; tidak ada putar otomatis |
| Gerak | Menghormati `prefers-reduced-motion`; tidak ada animasi yang wajib ditonton |
| Fokus | Urutan fokus logis, cincin fokus terlihat, semua aksi bisa lewat keyboard dan pembaca layar |

Semua halaman lain memenuhi WCAG 2.2 AA, termasuk target sentuh minimal 24 x 24 px, label formulir, pesan galat yang terhubung ke kolomnya, dan alternatif teks untuk peta panas (tabel 10 sel teratas di bawah peta).

**Anggaran performa**

| Halaman | Anggaran |
| --- | --- |
| `/p` | JS awal maksimal 80 KB terkompresi; LCP di bawah 2,5 detik di jaringan Slow 4G; bisa dibuka luring |
| `/peta` | MapLibre dimuat lazy hanya di halaman ini; respons peta panas di bawah 150 KB terkompresi; geser jam di-debounce 150 ms |
| Semua | Font sistem (tanpa unduh font), gambar WebP atau AVIF dengan ukuran eksplisit, CLS di bawah 0,1 |

**Aturan performa backend**

| Area | Aturan |
| --- | --- |
| Thread | `spring.threads.virtual.enabled=true`; pekerjaan terjadwal memakai executor terbatas |
| Basis data | HikariCP maksimal 10 koneksi; `statement_timeout` 5 detik untuk API dan 120 detik untuk job; semua kueri di jalur panas punya indeks (bagian 12) dan dicek `EXPLAIN` |
| N+1 | Dilarang; gunakan proyeksi DTO atau fetch join. Test integrasi memeriksa jumlah kueri untuk endpoint daftar (maksimal 3) |
| Tulis massal | `COPY` atau batch JDBC 500 baris; tidak ada insert per baris dalam loop |
| Pra-hitung | Skor dasar di `cell_base_score`; jadwal dihitung sekali per hari dan hanya diulang saat ada pemicu |
| Cache | Caffeine: peta panas per (dagangan, jenis hari, jam, versi model) 10 menit; matriks waktu tempuh per hari; cuaca per jam. Kunci cache selalu memuat versi model |
| Paginasi | Semua daftar admin dipaginasi, maksimal 100 per halaman |
| HTTP keluar | Timeout eksplisit, retry dengan backoff hanya untuk operasi idempoten, tidak pernah di dalam transaksi |
| GraphHopper | Profil disiapkan saat start (CH atau LM), graf dimuat dari disk; matriks dihitung paralel per baris |
| Kompresi | Brotli atau gzip di Caddy; JSON tanpa field kosong |

**PWA**

- `@vite-pwa/sveltekit` dengan manifest bahasa Indonesia, ikon 192 dan 512 px, `display: standalone`.
- Strategi cache: shell aplikasi di-precache; `GET /api/v1/me/plan` network-first dengan cadangan cache; audio cache-first sampai versi jadwal berubah; peta dan admin tidak di-cache.
- Saat luring, `/p` menampilkan jadwal terakhir dengan keterangan jam simpan; laporan yang ditekan saat luring disimpan di IndexedDB dan dikirim ulang saat online, idempoten berdasarkan `planStopId`.

## 20. Pengujian, validasi, dan edge case

Sebuah fitur baru dianggap selesai bila test-nya hijau di CI dan edge case terkait di tabel bawah lulus. Edge case ditulis sebagai test lebih dulu, baru implementasi.

**Lapisan uji**

| Lapisan | Alat | Cakupan |
| --- | --- | --- |
| Unit murni | JUnit 5, AssertJ, jqwik untuk uji properti | `scoring`, `planner`, pembentuk alasan, naskah TTS, parser jam |
| Arsitektur | ArchUnit | Paket murni, arah lapisan, controller tanpa repository |
| Integrasi | Testcontainers dengan image `postgis/postgis` | Repository, migrasi Flyway, kueri spasial, outbox dengan `SKIP LOCKED`, Spring Session |
| Kontrak | springdoc dan uji snapshot `openapi.json` | Perubahan kontrak terdeteksi dan harus disengaja |
| Webhook | MockMvc dengan payload contoh Meta dan tanda tangan asli | Verifikasi, idempotensi, status |
| Frontend unit | Vitest | Format jam, logika antrean laporan luring, pemetaan galat |
| End-to-end | Playwright dengan axe | Alur simulator, mode lansia, pendamping, admin; nol pelanggaran serius |
| Performa | Lighthouse CI, uji muat ringan k6 untuk `/api/v1/map/heat` dan `/api/v1/me/plan` | Anggaran di bagian 19 |

**Evaluasi model.** `./gradlew :api:evaluate` membaca `data/eval/interviews.csv`, menghitung M1 (hit rate 3 teratas) dan M2 (Spearman) beserta pembanding sel acak (rata-rata 1.000 kali acak) dan pembanding kepadatan POI saja, lalu menulis `docs/eval/report-<tanggal>.md`.

**Edge case**

| ID | Kasus | Perilaku yang benar |
| --- | --- | --- |
| EC-01 | Rumah pedagang di luar wilayah layanan | Pendaftaran ditolak dengan `OUTSIDE_SERVICE_AREA` dan pesan yang jelas |
| EC-02 | Tidak ada titik singgah legal dalam jangkauan | Jadwal `CANCELLED` dengan `NO_FEASIBLE_PLAN` dan pesan sopan |
| EC-03 | Jam kerja melewati tengah malam (misalnya 18.00 sampai 02.00) | Jadwal dibuat untuk tanggal mulai; slot melintasi tanggal dengan benar |
| EC-04 | Jam kerja kurang dari 60 menit | Ditolak di validasi |
| EC-05 | Zona larangan baru memotong titik yang sedang berjalan | Pedagang diberi tahu dan diarahkan ke titik berikutnya atau cadangan |
| EC-06 | Dua pedagang kopi diarahkan ke sel yang sama pada jam sama | Pedagang kedua mendapat skor lebih rendah karena `P`; titik berbeda bila ada alternatif setara |
| EC-07 | Pedagang tidak pernah melapor | Tidak dianggap sepi; skor bertumpu pada model |
| EC-08 | Satu akun mengirim laporan Sepi berulang ke satu sel | Bobot laporan keempat dan seterusnya dalam seminggu bernilai 0 |
| EC-09 | Tombol laporan ditekan dua kali | Satu laporan tersimpan (unique `vendor_id`, `plan_stop_id`) |
| EC-10 | Meta mengirim ulang webhook yang sama | Diproses sekali |
| EC-11 | Tanda tangan webhook salah | 401, tidak ada efek samping |
| EC-12 | Jendela 24 jam sudah tertutup saat jam laporan | `ASK_REPORT` dilewati, tidak mengirim template |
| EC-13 | Batas 6 pesan per hari tercapai | Pesan berikutnya tidak dikirim, dicatat di log |
| EC-14 | Open-Meteo tidak bisa dihubungi | Pengali cuaca 1,0 dan label alasan tidak menyebut cuaca |
| EC-15 | Layanan TTS gagal | Template tetap terkirim; tombol Dengarkan membalas teks jadwal |
| EC-16 | Pedagang menekan Libur setelah titik pertama berjalan | Sisa jadwal dibatalkan, laporan titik pertama tetap bisa dikirim |
| EC-17 | Pedagang menekan Habis lalu Habis lagi | Idempoten, satu pesan konfirmasi |
| EC-18 | Tautan masuk dipakai dua kali atau kedaluwarsa | `LINK_EXPIRED` dan halaman meminta tautan baru |
| EC-19 | Pendamping membuka pedagang milik pendamping lain | 404 |
| EC-20 | Hari libur nasional di hari kerja | Jenis hari `HOLIDAY`, profil kantor dan sekolah turun |
| EC-21 | Sel dengan POI sangat sedikit | Label `PERKIRAAN` dan alasan tidak mengarang |
| EC-22 | Laporan titik bertuan di dekat rute hari ini | Titik dalam 100 m ditahan untuk jadwal berikutnya; jadwal yang berjalan tidak diubah kecuali admin memverifikasi |
| EC-23 | Simulator dibuka banyak tab sekaligus | Tiap tab sesi sendiri; batas 10 sesi per jam per IP |
| EC-24 | Jam simulator dimajukan melewati semua titik | Simulator menampilkan ringkasan hari dan tombol mulai ulang |
| EC-25 | Laporan ditekan saat luring di `/p` | Disimpan di IndexedDB, terkirim saat online, tidak ganda |
| EC-26 | Unggahan GeoJSON rusak atau lebih dari 2 MB | Ditolak dengan pesan per kesalahan, tidak ada data parsial |
| EC-27 | Pedagang mencabut persetujuan | Data pribadi dihapus dalam 24 jam, laporan dianonimkan, pesan terjadwal dibatalkan |
| EC-28 | Pemutakhiran versi model di tengah hari | Jadwal yang sudah dikirim tetap memakai versi lama sampai ada pemicu buat ulang |
| EC-29 | GraphHopper belum siap saat aplikasi start | Endpoint jadwal mengembalikan `UPSTREAM_UNAVAILABLE`; `DailyPlanJob` menunggu sampai siap |
| EC-30 | Dua instance job berjalan bersamaan (misalnya restart) | `SKIP LOCKED` dan `dedupe_key` mencegah pesan ganda |
| EC-31 | HP tanpa kunci layar atau browser tanpa dukungan WebAuthn | Tombol sidik jari tidak tampil; tautan WhatsApp dan kata sandi pendamping tetap jalan |
| EC-32 | HP pedagang hilang | Pendamping mencabut semua passkey lewat API-25; semua sesi pedagang berakhir; pedagang masuk lagi lewat tautan baru |
| EC-33 | Domain berubah setelah passkey dipakai | Passkey lama tidak berlaku karena terikat `rpId`; pengguna masuk lewat cadangan lalu mendaftar ulang. Domain wajib final sebelum pilot (D-01) |
| EC-34 | Admin yang sudah punya passkey mencoba login dengan kata sandi | 403 `PASSKEY_REQUIRED`, dicatat di audit |
| EC-35 | Tantangan passkey kedaluwarsa atau dipakai ulang | Ditolak; halaman menawarkan coba lagi dan tautan WhatsApp |
| EC-36 | Tautan dibuka di browser dalam aplikasi yang tidak mendukung passkey | Masuk lewat tautan tetap berhasil; ajakan passkey disertai saran membuka di Chrome atau Safari |
| EC-37 | Alasan dikirim dua kali atau lebih dari 24 jam setelah laporan | Alasan pertama yang dipakai; setelah 24 jam ditolak `REASON_WINDOW_CLOSED` dengan pesan sopan |
| EC-38 | Laporan Sepi dengan alasan Hujan | Tidak menurunkan kualitas sel; tetap muncul di analisis |
| EC-39 | Tidak ada laporan untuk satu titik | Kunjungan `TIDAK_DIKETAHUI`; tidak dianggap sepi dan tidak dianggap didatangi |
| EC-40 | "Saya jualan di sini" berada di dalam zona larangan | Tercatat di riwayat, tetapi titik itu tidak pernah direkomendasikan; analisis menampilkannya sebagai permintaan di zona larangan |
| EC-41 | Titik dengan kurang dari 3 laporan yang dihitung | Tidak masuk daftar meleset; tampil sebagai "data belum cukup" |
| EC-42 | Pedagang mencabut persetujuan | Riwayat kunjungan dan hasil harian dianonimkan bersama laporan dalam 24 jam (EC-27) |

## 21. Deploy, checklist pengumpulan, dan keputusan terbuka

Produksi berjalan di satu VPS dengan Docker Compose: PostgreSQL, aplikasi Spring Boot (yang sudah memuat frontend), dan Caddy untuk TLS. Deploy pertama dilakukan Minggu 22 November malam supaya link sudah hidup sejak awal.

**Layanan**

| Layanan | Image | Catatan |
| --- | --- | --- |
| `db` | `postgis/postgis` (PostgreSQL 16) | Volume `pgdata`; port tidak dibuka ke luar |
| `app` | Dibangun dari `deploy/Dockerfile` (Node untuk web, Gradle untuk API, JRE 21 untuk runtime) | Volume `appdata` di `/data` (graf, audio, cadangan); pengguna non-root |
| `caddy` | `caddy` | TLS otomatis, HSTS, kompresi, proxy ke `app:8080` |

**Variabel lingkungan:** `DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_BASE_URL`, `MEDIA_SIGNING_KEY`, `WA_PHONE_NUMBER_ID`, `WA_ACCESS_TOKEN`, `WA_APP_SECRET`, `WA_VERIFY_TOKEN`, `GOOGLE_APPLICATION_CREDENTIALS`, `LLM_BASE_URL`, `LLM_MODEL`, dan `LLM_API_KEY` (ketiganya opsional, nama penyedia tidak muncul di kode), `TILE_STYLE_URL`, `SEED_ON_START`. `rpId` dan origin passkey diturunkan dari `APP_BASE_URL`. Contohnya ada di `.env.example` tanpa nilai rahasia.

**Operasi**

- Cadangan `pg_dump` setiap pukul 03.30, disimpan 7 hari di `/data/backup`, dan diunduh ke laptop sebelum submit. Satu kali uji pulih wajib dilakukan sebelum feature freeze.
- Monitor uptime eksternal setiap 5 menit ke `/actuator/health`.
- CI GitHub Actions: `api` (Spotless, Checkstyle, Error Prone, test termasuk Testcontainers), `app` (ESLint, `svelte-check`, Vitest, build, Playwright dengan axe), lalu build image di cabang `main`.
- Rulebook membolehkan domain gratis maupun berbayar asalkan berfungsi; pilih yang stabil sampai final 10 Desember.

**Checklist pengumpulan** (sesuai rulebook kategori Website)

- [ ] URL website aktif dan bisa diakses kapan saja, termasuk `/coba` dan `/peta` tanpa login
- [ ] Repo GitHub publik dan aktif, README berisi cara menjalankan, akun demo pendamping, atribusi data, dan lisensi
- [ ] Proposal di template resmi tanpa mengubah struktur, maksimal 25 halaman di luar sampul, daftar pustaka, dan lampiran
- [ ] Surat pernyataan orisinalitas
- [ ] Video YouTube maksimal 5 menit dengan judul "Nama Tim | SoftDev - SEVENT X National Competition"
- [ ] Hasil evaluasi lapangan (M1, M2, M6) di `docs/eval` dan di proposal
- [ ] Riwayat Git rapi dengan pesan commit Gitmoji yang menyebut pekerjaan nyata
- [ ] Cadangan basis data terakhir tersimpan di laptop

**Keputusan terbuka**

| ID | Keputusan | Batas |
| --- | --- | --- |
| D-01 | Domain yang dipakai. Wajib final sebelum pilot karena passkey terikat ke domain | Sabtu 21 November malam |
| D-02 | Pembagian pemilik: siapa memegang backend, frontend, data dan wawancara, proposal dan video | Sabtu 21 November malam |
| D-03 | Akun Google Cloud untuk TTS dan STT (butuh billing aktif walau masih kuota gratis); bila tidak ada, audio memakai rekaman cadangan dan STT ditunda | Minggu 22 November |
| D-04 | Akun Meta developer, nomor tes WhatsApp, dan pengajuan empat template | Sabtu 21 November malam |
| D-05 | Lokasi wawancara lapangan dan pembagian tim | Sabtu 21 November malam |
| D-06 | Kunci API LLM untuk ekstraksi profil suara (opsional) | Kamis 26 November |
| D-07 | Nilai profil jam dan kecocokan dagangan setelah wawancara | Minggu 22 November malam |
