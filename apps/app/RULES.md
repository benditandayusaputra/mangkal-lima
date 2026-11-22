# Frontend Mangkal (apps/app)

Baca juga `RULES.md` dan `SECURITY.md` di root. Rencana kerja dan checklist: `PLAN.md` di folder ini. Spesifikasi: `docs/prd.md` bagian 8, 9, 13, dan 19.

Stack: SvelteKit 2, Svelte 5 (runes), TypeScript strict, Tailwind, `adapter-static` dengan fallback `index.html`, `@vite-pwa/sveltekit`, MapLibre GL, h3-js, openapi-typescript dan `openapi-fetch`, MSW, Vitest, Playwright dengan `@axe-core/playwright`.

## Struktur

- `src/routes/` dengan grup `(public)`, `(vendor)`, `(companion)`, `(admin)` sesuai peta situs PRD bagian 8. Penjaga peran ada di `+layout.ts` tiap grup.
- `src/lib/api/`: `schema.d.ts` hasil `npm run gen:api` (jangan diedit tangan), `client.ts`, `errors.ts`.
- `src/lib/components/`: komponen dasar dan komponen lansia. `src/lib/features/`: peta, coba, pedagang, pendamping, admin.
- `src/lib/i18n/id.json`: semua teks UI. Tidak ada teks yang di-hardcode di komponen.
- `src/lib/styles/tokens.css`: token warna, tipografi, jarak, radius. Tidak ada warna hex di luar token.

## Acuan desain

- Standar UI/UX ada di `docs/ui-ux.md`; ikuti checklist di bagian akhirnya untuk setiap layar baru.
- Acuan tampilan ada di `referensi_desain/index.html` (17 layar). Ikuti tata letak, hierarki, ikon, dan teksnya.
- Kode di dalam berkas itu React dari CDN dan hanya untuk acuan. Jangan menyalin kode, skrip CDN, atau gaya inline-nya; bangun ulang dengan komponen Svelte dan token di `tokens.css`.
- Bila acuan bertentangan dengan aturan mode lansia, aksesibilitas, atau PRD bagian 9, aturan yang menang.

## Svelte 5

- Hanya runes: `$state`, `$derived`, `$props`, dan `$effect` seperlunya (bukan untuk menurunkan data). Tanpa `export let`, tanpa `$:`, tanpa store global selain sesi.
- State bersama ditulis sebagai kelas di `*.svelte.ts`. Logika yang bisa diuji dipisah dari komponen.
- Props selalu bertipe. Pakai snippet, bukan slot lama.
- Komponen maksimal 200 baris.

## API

- Semua panggilan lewat `src/lib/api/client.ts`. Tidak ada `fetch` langsung ke `/api` di luar klien itu.
- Tipe hanya dari `schema.d.ts`. Enum tidak diketik ulang.
- Middleware klien mengirim `X-XSRF-TOKEN` dari cookie `XSRF-TOKEN` untuk semua metode selain GET.
- Galat problem+json diubah menjadi `ApiError` berisi `code`; `errors.ts` memetakan `code` ke kunci pesan di `id.json`.
- Mock MSW memakai `docs/api/examples/*.json` dan aktif bila `VITE_API_MOCK=1`.
- Passkey hanya lewat `src/lib/auth/passkey.ts` (`@simplewebauthn/browser`). Tombol passkey hanya tampil bila `PublicKeyCredential` tersedia dan `isUserVerifyingPlatformAuthenticatorAvailable()` bernilai benar, dan selalu ada jalan cadangan.

## Mode lansia (`/p`, `/p/jadwal`, `/p/atur`)

- Teks isi minimal 20 px dan judul 28 px, tetap terbaca saat zoom 200%.
- Tombol tinggi minimal 56 px, selebar layar, jarak minimal 12 px, maksimal tiga tombol aksi per layar.
- Kontras minimal 7:1 untuk teks utama. Warna selalu didampingi ikon dan kata. Ikon selalu berlabel.
- Tanpa peta interaktif. Lokasi dibuka di aplikasi peta bawaan HP.
- Tanpa putar otomatis, tanpa gestur yang wajib (geser saja tidak cukup), tanpa batas waktu.
- Luring: jadwal terakhir tetap tampil dengan jam simpan; laporan masuk antrean IndexedDB dan dikirim ulang saat online, idempoten per `planStopId`.

## Aksesibilitas

- WCAG 2.2 AA di semua halaman: HTML semantik, label untuk setiap input, galat terhubung ke kolomnya, cincin fokus terlihat, skip link, fokus pindah ke judul setiap navigasi, `aria-live` untuk status.
- Peta panas punya alternatif teks berupa tabel 10 sel teratas.
- Hormati `prefers-reduced-motion`.

## Performa

- JS awal `/p` maksimal 80 KB gzip (dicek `tests/bundle.e2e.ts`); Lighthouse CI menjaga performa 85 dan aksesibilitas 95. LCP di bawah 2,5 detik pada Slow 4G. CLS di bawah 0,1.
- MapLibre dan h3-js hanya lewat dynamic import di rute peta dan simulator.
- Font sistem, tanpa unduh font. Gambar WebP atau AVIF dengan ukuran eksplisit.
- Geser jam di peta di-debounce 150 ms.

## Keamanan

- `{@html}` dilarang.
- Tidak ada token atau data sesi di `localStorage` atau `sessionStorage`; sesi hanya lewat cookie HttpOnly.
- IndexedDB hanya untuk antrean laporan dan jadwal terakhir, dan dikosongkan saat logout.
- Pesan galat login tidak membocorkan apakah sebuah akun ada.

## Test

- Vitest untuk logika di `src/lib/**`.
- Playwright dengan axe untuk setiap rute, nol pelanggaran serius atau kritis. Edge case diberi tag `@ec-<id>`, alur utama diberi tag `@smoke`.

## Perintah

```bash
npm run dev
VITE_API_MOCK=1 npm run dev
npm run gen:api
npm run check
npm run lint
npm run test
npm run test:e2e
npm run lighthouse
npm run build
```
