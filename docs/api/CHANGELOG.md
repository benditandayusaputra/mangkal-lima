# Perubahan kontrak API

## 2026-11-29

- Tambahan (tidak memecah): `POST /webhooks/waha` menerima event WAHA (gateway WhatsApp yang dipasang sendiri). Body ditandatangani HMAC-SHA512 dengan `WAHA_WEBHOOK_SECRET` di header `X-Webhook-Hmac`; tanda tangan salah ditolak `401`. Hanya event `message` dari chat pribadi yang diproses. Pengiriman memakai WAHA bila `WA_PROVIDER=waha`; tombol dikirim sebagai pilihan bernomor dan balasan angka atau judul tombol dibaca sebagai tombol.
- Perubahan akses: `GET /api/v1/map/heat` dan `GET /api/v1/map/cells/{cell}` kini perlu sesi masuk (peran apa saja) dan mengembalikan `401 UNAUTHENTICATED` untuk tamu. `GET /api/v1/map/meta` tetap publik karena dipakai simulator dan formulir pendamping.
- Tambahan (tidak memecah): `PlanStopView` kini memuat `place` (nama tempat untuk judul) dan `whereabouts` (keterangan posisi, boleh kosong), keduanya wajib dan diturunkan dari `label`.
- Tambahan (tidak memecah): `POST /api/v1/admin/maps-links/resolve` menerima `{ "url": "..." }` dan mengembalikan `GeoPoint`. Link Google Maps lengkap dibaca langsung; link pendek `maps.app.goo.gl` diikuti paling banyak tiga redirect, hanya ke host Google Maps. Link tanpa koordinat ditolak `422 VALIDATION_FAILED`. Hanya admin dan superadmin.

## 2026-11-27

- Tambahan (tidak memecah): `HeatCell` pada `GET /api/v1/map/heat` kini memuat `kelurahan` (opsional), supaya tabel sel teratas bisa menyebut wilayahnya.
- Tambahan (tidak memecah): `GET /api/v1/auth/demo` mengembalikan daftar akun demo (`DemoAccountsView`, kosong bila `DEMO_LOGIN_ENABLED` mati), dan `POST /api/v1/auth/demo/{account}` dengan `account` salah satu `VENDOR`, `COMPANION`, `ADMIN` langsung membuat sesi dan mengembalikan `SessionUser`. `404` bila demo login mati.
- Tambahan (tidak memecah): `GET /api/v1/companion/vendors/{id}/plan/preview` mengembalikan `PlanView` perkiraan jadwal besok. Jadwal dihitung dengan planner yang sama tetapi tidak disimpan dan tidak mengirim pesan, sehingga `planId` dan `id` titiknya tidak bisa dipakai di endpoint lain. Bila jadwal besok sudah ada, jadwal itu yang dikembalikan. `404` bila besok bukan hari kerja pedagang.
- Tambahan (tidak memecah): `VendorUpdateRequest` (`PATCH /api/v1/companion/vendors/{id}`) kini menerima `removeWaPhone` untuk menghapus nomor WhatsApp dan `consentWhatsapp` untuk memberi atau mencabut persetujuan WhatsApp. Mengirim `waPhone` bersama `removeWaPhone: true` ditolak `422`. Perubahan persetujuan dicatat di audit log.
- Tambahan (tidak memecah): `VendorDetail` kini memuat `consentWhatsapp` (wajib).
- Tambahan (tidak memecah): `PartnerView` kini memuat `sheltered` (wajib) dan `capacity` (opsional), sehingga formulir ubah titik mitra tidak lagi mengosongkan keduanya.

## 2026-11-26

- Semua endpoint API-01 sampai API-63 kini diimplementasikan; tidak ada lagi respons 501.
- Tambahan (tidak memecah): `POST /api/v1/admin/jobs/{job}` dengan `job` salah satu `BASE_SCORES`, `DAILY_PLANS`, `WEATHER`, `QUALITY`. Memicu job yang biasanya terjadwal, mengembalikan `202` dengan `JobStatusView`. Hanya admin dan superadmin.
- Tambahan (tidak memecah): enum `AdminJob` di skema.
- Enum `ProductType`, `VehicleType`, dan `Confidence` dipindah antarpaket Java; nama dan nilai skema OpenAPI tidak berubah.
