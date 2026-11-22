# Standar UI/UX Mangkal

Standar ini berlaku untuk semua layar di `apps/app`: publik, mode lansia (`/p`), pendamping, dan admin. Isinya adalah aturan yang sudah dipakai di kode, bukan usulan. Bila ada yang bertentangan, urutan yang menang: PRD bagian 9 dan 19, lalu `apps/app/RULES.md`, lalu dokumen ini, lalu `referensi_desain/index.html`.

Setiap komponen atau layar baru wajib lolos [checklist di bagian akhir](#checklist-sebelum-merge).

## 1. Prinsip

1. **Pedagang lansia adalah patokan.** Kalau sebuah layar nyaman untuk Pak Darto (67 tahun, tidak mengetik), layar itu nyaman untuk semua orang.
2. **Tanpa mengetik.** Aksi harian selesai dengan ketukan. Teks bebas hanya pilihan, tidak pernah wajib.
3. **Jujur.** Tidak ada angka, testimoni, atau klaim yang belum ada datanya. Yang belum ada ditulis "setelah uji coba", bukan angka karangan. Tidak menjanjikan hasil ("biasanya ramai", bukan "pasti ramai").
4. **Satu sumber gaya.** Warna, ukuran teks, radius, dan bayangan hanya dari token. Teks hanya dari `id.json`.

## 2. Warna

Semua warna ada di `apps/app/src/lib/styles/tokens.css` sebagai token Tailwind (`bg-surface`, `text-ink`, dan seterusnya). Warna hex di komponen dilarang; satu-satunya pengecualian adalah isi berkas SVG ilustrasi.

### Token dan pemakaiannya

| Token | Terang | Gelap | Dipakai untuk |
| --- | --- | --- | --- |
| `canvas` | `#f4f6f5` | `#0e1513` | Latar halaman dan bagian selang-seling |
| `surface` | `#ffffff` | `#16201d` | Kartu, header, panel |
| `ink` | `#13201d` | `#e8efec` | Teks utama |
| `ink-muted` | `#55625f` | `#a9b8b3` | Teks pendukung dan paragraf pembuka |
| `ink-subtle` | `#4e5b58` | `#b4c2be` | Teks sekunder di mode lansia (tetap 7:1) |
| `line`, `line-soft` | `#cbd4d1`, `#e3e8e6` | `#34433e`, `#24302c` | Garis tepi tombol sekunder, pemisah |
| `brand` | `#075a4f` | `#3cc4ae` | Tombol utama, ikon aktif, tautan |
| `brand-strong` | `#043d36` | `#5fd4c0` | Hover tombol utama |
| `brand-bright` | `#0e8c7a` | `#5fd4c0` | Sorotan kata di judul, ikon centang |
| `brand-soft`, `brand-tint` | `#e3f3ef`, `#cfeae3` | `#15332e`, `#1d4740` | Latar lencana ikon dan pil |
| `on-brand`, `on-brand-muted` | `#ffffff`, `#cdebe4` | `#06231f`, `#0e4038` | Teks di atas `bg-brand` |
| `accent` | `#ffb020` | `#ffb020` | Tombol sekunder di atas latar brand, cincin fokus |
| `on-accent` | `#13201d` | `#13201d` | Teks di atas `bg-accent` (jangan `text-ink`) |
| `accent-soft`, `accent-text` | `#fff4db`, `#8a5a00` | `#3a2c0c`, `#ffcb66` | Pil jam, kartu peringatan ringan |
| `success`, `danger`, `info` dan versi `-soft` | | | Status Ramai, Sepi, Biasa, dan galat; selalu dengan ikon dan kata |
| `footer` | `#13201d` | `#0a100e` | Latar footer, selalu gelap |
| `on-ink-muted` | `#b8c2bf` | `#b8c2bf` | Teks di footer |
| `pattern` | `#a9d9cb` | `#1f4a42` | Corak latar hero |
| `art-blush`, `art-mint`, `art-sun` | pastel | sama | Panel ilustrasi; sengaja tidak berubah di tema gelap |
| `heat-1` sampai `heat-6` | | sama | Skala peta panas, dari rendah ke tinggi |

### Aturan

- **Teks di atas warna berisi** memakai pasangan `on-*`: `bg-brand text-on-brand`, `bg-accent text-on-accent`. Di atas `bg-heat-6` pakai `text-white`.
- **Jangan menyandarkan arti pada warna saja.** Ramai, Biasa, Sepi selalu berupa ikon (naik, datar, turun) ditambah kata. Pemetaannya ada di `features/pedagang/tones.ts`.
- **Kontras:** teks utama minimal 7:1 dan teks lain minimal 4,5:1, di kedua tema. Hitung ulang rasio bila menambah atau mengubah token.

## 3. Tema terang dan gelap

- Kunjungan pertama mengikuti pengaturan tema di perangkat. Pengguna bisa menggantinya lewat tombol bulan atau matahari di header publik ("Tema gelap"), dan pilihannya diingat di perangkat itu, termasuk di `/p`.
- Tema tidak boleh berkedip saat halaman dibuka: tampilan langsung muncul dalam tema yang benar.
- Komponen cukup memakai token; token gelap ada di blok `[data-theme='dark']` di `tokens.css`. Pengecualian memakai varian `dark:`, misalnya logo terang (`logo.webp`) dan logo bertulisan terang untuk latar gelap (`logo-dark.webp`).
- Ilustrasi yang berdiri di atas latar halaman diberi panel terang di tema gelap: `dark:rounded-[2.5rem] dark:bg-art-mint dark:p-5`.
- Footer selalu gelap di kedua tema.

## 4. Tipografi

Font sistem (`system-ui`, Segoe UI, Roboto), tanpa unduh font (PRD bagian 19). Tampilan huruf sedikit berbeda antarperangkat; itu diterima.

### Skala

| Kelas | Ukuran | Tinggi baris | Tebal | Untuk |
| --- | --- | --- | --- | --- |
| `text-display` | 32 sampai 56 px (fluida) | 1,04 | 800, jarak huruf -0,035em | Satu judul utama per halaman (`h1` hero) |
| `text-heading` | 30 sampai 44 px (fluida) | 1,1 | 800, jarak huruf -0,028em | Judul bagian (`h2`) |
| `text-title` | 21 px | 1,3 | 700 | Judul kartu besar (`h3`) |
| `text-lead` | 18 sampai 20 px (fluida) | 1,6 | 400 | Paragraf pembuka di bawah judul |
| `text-lg` | 18 px | | 700 | Judul kartu ringkas |
| `text-base` | 16 px | 1,6 | 400 | Isi kartu |
| `text-sm` | 14 px | | 600 | Label kecil, tanggal, atribusi |
| `text-lansia`, `text-lansia-title`, `text-lansia-display` | 20, 28, 40 px | | | Mode lansia |

### Aturan

- **Satu `h1` per halaman.** Urutan judul tidak melompat (`h1`, lalu `h2`, lalu `h3`).
- **Pemenggalan baris:** `h1` sampai `h3` otomatis `text-wrap: balance` dan `p` otomatis `text-wrap: pretty` (di `app.css`). Judul dan isi kartu yang bukan elemen judul diberi `text-balance` atau `text-pretty` sendiri.
- **Judul yang barisnya penting ditulis per baris.** Contoh judul hero: tiga `span` blok ("Tahu harus", "mangkal di mana,", "jam berapa."), dan ukurannya dijaga supaya tetap tiga baris dari layar 320 px sampai desktop.
- **Panjang baris:** paragraf pembuka maksimal sekitar 42ch, judul bagian di wadah `max-w-3xl`, paragraf di bawahnya `max-w-2xl`.
- **Tebal 800 hanya untuk judul.** Label dan judul kartu memakai 600 atau 700; isi memakai 400.
- **Dilarang:** label kecil berhuruf kapital dengan jarak huruf lebar di atas judul. Pola pembuka bagian adalah judul ditambah satu kalimat pembuka (`SectionHeading.svelte`).
- **Penulisan:** jam "05.00", rentang "25 sampai 27 November", tanpa em dash. Nama yang memakai tanda hubung dan tidak boleh terpotong ditulis dengan tanda hubung tak terpisahkan (U+2011), misalnya "Open‑Meteo".

## 5. Tata letak dan jarak

| Aturan | Nilai |
| --- | --- |
| Lebar konten | `max-w-6xl`, padding samping `px-5` |
| Jarak vertikal bagian | `py-16`, dan `md:py-24` di layar sedang ke atas |
| Jarak judul bagian ke isi | `gap-8` sampai `gap-10` |
| Jarak antarkartu | `gap-3` (daftar) sampai `gap-5` (grid kartu bergambar) |
| Dua kolom teks dan gambar | Mulai `lg` (1024 px). Di bawahnya satu kolom, gambar di bawah teks |
| Grid tiga kartu | Mulai `md` (768 px) |
| Latar bagian | Selang-seling `bg-surface` dan `canvas` supaya batas bagian terbaca tanpa garis |
| Radius | `rounded-button` 16 px, `rounded-card` 20 px, `rounded-3xl` 24 px untuk kartu bergambar, `rounded-pill` untuk pil |
| Bayangan | `shadow-card` untuk kartu, `shadow-raised` untuk tombol utama dan kartu yang melayang |

Ritme hero: lencana, lalu `mt-6` judul, `mt-5` paragraf, `mt-8` tombol, `mt-8` poin keunggulan dengan garis pemisah. Elemen yang berhubungan lebih rapat daripada yang tidak.

## 6. Komponen

### Tombol

| Jenis | Kelas inti | Kapan |
| --- | --- | --- |
| Utama | `min-h-14 rounded-button bg-brand text-on-brand shadow-raised font-bold text-[17px]` | Satu aksi terpenting per bagian |
| Sekunder | `min-h-14 rounded-button border-[1.5px] border-line bg-surface text-ink` | Aksi pendamping |
| Di atas latar brand | Utama `bg-accent text-on-accent`, sekunder bergaris `border-on-brand-muted` | Ajakan penutup |
| Ikon saja | `size-11 rounded-xl` dengan `aria-label` | Hanya di header publik (tombol tema) |

- Tombol selalu berisi ikon dan kata, kecuali tombol ikon saja di atas.
- Di HP tombol selebar layar dan bertumpuk (`w-full sm:w-auto`, `flex-col sm:flex-row`); di layar lebar berdampingan.
- Mode lansia: tinggi minimal 56 px, selebar layar, jarak minimal 12 px, maksimal tiga tombol aksi per layar. Pilihan besar memakai `components/lansia/BigChoice.svelte`.

### Kartu dan lencana ikon

- Kartu: `rounded-card` atau `rounded-3xl`, `bg-surface`, `shadow-card`, padding 16 sampai 22 px.
- Kartu dengan ikon di HP menaruh ikon dan judul dalam satu baris, lalu isi di bawahnya selebar kartu, supaya teks tidak terjepit kolom ikon.
- Lencana ikon: kotak `size-8` sampai `size-12`, `rounded-lg` sampai `rounded-2xl`, latar `-soft` dengan ikon warna yang sama (`bg-brand-soft text-brand`, `bg-danger-soft text-danger`).

### Struktur halaman publik

- **Header:** menempel di atas (`sticky top-0`), latar `bg-surface/90` dengan blur, logo di kiri, tautan dan tombol tema di kanan. `html` diberi `scroll-padding-top: 5rem` supaya judul yang dituju tidak tertutup.
- **Footer:** tiga kolom (logo dan deskripsi, "Jelajahi", "Informasi"), lalu garis pemisah, atribusi data, kredit, dan hak cipta. Di HP bertumpuk. Area sentuh tautan minimal 44 px.
- **Pembuka bagian:** `SectionHeading` (judul `h2` dan satu kalimat pembuka).

### State wajib

Setiap layar yang memuat data punya empat state (PRD bagian 8): memuat (skeleton, bukan spinner kosong), kosong (kalimat penjelas dan satu aksi), galat (pesan manusiawi dan tombol coba lagi), dan luring khusus `/p` (data terakhir dengan jam simpan).

## 7. Ikon

- Semua ikon ada di `src/lib/components/icons.ts` dan dipakai lewat `Icon.svelte`. Tidak ada pustaka ikon luar.
- Gaya: kisi 24 x 24, garis `currentColor` setebal 2,2, ujung dan sudut membulat, tanpa isian.
- Ukuran: `sm` 16, `md` 18, `base` 20, `lg` 26 px.
- Ikon selalu `aria-hidden` dan didampingi kata. Pilih ikon yang konkret sesuai arti: hadiah untuk gratis, jari mengetuk untuk tanpa mengetik, sinyal coret untuk luring. Hindari ikon generik seperti tanda centang berulang.

## 8. Ilustrasi

- **Gaya:** mengikuti logo. Garis hijau tua `#064842` setebal 5, isian oranye `#ffb020`, putih, dan hijau mint; latar belakang (gedung, pohon, awan) tanpa garis dan berwarna lembut; bayangan tipis di bawah benda.
- **Figur manusia:** dari Open Peeps (CC0), garisnya diwarnai ulang ke hijau tua dan ditebalkan supaya setebal garis benda. Kulit terang (`#edbe94`, `#f4d2b0`), baju berwarna terang, tanpa motif gelap. Ekspresi ramah (Smile, Calm); ekspresi khawatir hanya untuk menggambarkan masalah.
- **Pemakaian:** SVG di `static/ilustrasi/`, ditampilkan dengan ukuran tetap supaya tata letak tidak bergeser saat gambar muncul. Ilustrasi bersifat dekoratif (`alt=""`); pesannya selalu juga ada di teks.
- **Gerak di dalam SVG** (pin naik turun, matahari berdenyut) boleh, asal ada `@media (prefers-reduced-motion: reduce)` yang mematikannya.
- **Isi jujur:** ilustrasi hanya menggambarkan fitur yang ada. Contoh: ilustrasi peta panas memakai skala warna yang sama dengan `/peta`.
- **Corak latar** (`static/ilustrasi/corak.svg`: pin, jam, roda, garis rute) dipakai sebagai mask lewat kelas `.hero-pattern`, sehingga warnanya mengikuti token `pattern`.

## 9. Gerak

- Bagian halaman muncul pelan saat di-scroll lewat action `reveal` (`src/lib/util/reveal.ts`): pudar dan naik 28 px dalam 0,7 detik. Kartu dalam satu grup muncul bergiliran dengan jeda 90 sampai 120 ms.
- Hero dan elemen di layar pertama tidak dianimasikan, supaya isi utama langsung terbaca.
- Bila `prefers-reduced-motion: reduce`, `reveal` tidak dipasang sama sekali dan semua animasi CSS dimatikan.
- Tidak ada animasi yang wajib ditonton untuk memahami isi.

## 10. Aksesibilitas

- WCAG 2.2 AA untuk semua halaman; mode lansia mengikuti aturan PRD bagian 19 yang lebih ketat.
- Skip link di awal halaman; fokus pindah ke judul halaman setiap navigasi.
- Cincin fokus `outline: 3px solid` warna `focus`, jarak 3 px.
- Target sentuh minimal 24 x 24 px di halaman umum, 44 px untuk tautan footer dan tombol ikon, 56 px di mode lansia.
- Peta panas selalu punya alternatif tabel 10 sel teratas.
- Setiap rute diuji Playwright dengan axe: nol pelanggaran serius atau kritis, di tema terang dan gelap.

## 11. Konten dan microcopy

Aturan lengkap ada di PRD bagian 9. Ringkasnya:

- Bahasa Indonesia sopan seperti tetangga: pendek, "Pak" atau "Bu" untuk pedagang, tanpa istilah teknis (sel, skor, algoritma) di layar pedagang.
- Satu kalimat satu informasi, paling banyak 15 kata.
- Judul bagian di landing berbentuk pernyataan atau ajakan yang konkret ("Lihat jam dan tempat pembeli ramai"), bukan slogan kosong.
- Semua teks di `src/lib/i18n/id.json`; komponen tidak memuat teks.

## Checklist sebelum merge

- [ ] Warna, ukuran teks, radius, dan bayangan hanya dari token; tidak ada hex di komponen.
- [ ] Semua teks dari `id.json`, tanpa em dash, jam ditulis "05.00".
- [ ] Satu `h1`, urutan judul tidak melompat, judul memakai skala `text-display`, `text-heading`, atau `text-title`.
- [ ] Dicek di layar 320, 360, 390, 768, 1024, dan 1440 px: tidak ada kata yang tertinggal sendirian di baris judul, tombol rapi di HP.
- [ ] Dicek di tema terang dan gelap; teks di atas warna berisi memakai pasangan `on-*`.
- [ ] Ikon `aria-hidden` dan berpasangan dengan kata; status tidak hanya dibedakan warna.
- [ ] Ilustrasi baru mengikuti gaya bagian 8 dan punya ukuran tetap serta `alt` yang tepat.
- [ ] Animasi mati saat `prefers-reduced-motion`.
- [ ] Layar data punya state memuat, kosong, galat (dan luring untuk `/p`).
- [ ] Tes e2e dengan axe lulus di kedua tema; mode lansia memenuhi 20 px, 56 px, tiga tombol, dan 7:1.
