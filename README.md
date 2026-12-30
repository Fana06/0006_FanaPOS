# 0006_FanaPOS

Aplikasi kasir (Point of Sale) dan pencatatan keuangan UMKM berbasis Android menggunakan **Kotlin**, **Jetpack Compose**, arsitektur **MVVM**, **Navigation Compose**, **Retrofit + Kotlinx Serialization**, dan **JWT Authentication (Access & Refresh Token)**.

Repository ini disusun sesuai **SRS FanaPOS v0.2**, **Pedoman Project Akhir Pengembangan Aplikasi Mobile 2026**, serta pola implementasi perkuliahan (struktur package `modeldata`, `apiservice`, `repositori`, `viewmodel`, `view/route`, `view`, dan unit testing berbasis `FakeRepository` + `MainDispatcherRule`).

---

## Arsitektur & Teknologi

- **Bahasa & UI**: Kotlin + 100% **Jetpack Compose** Material 3 (`Halaman...`, `FanaPosTopAppBar`)
- **State Management (MVVM)**: ViewModel terpisah dari UI dengan `PenyediaViewModel.Factory`, `SavedStateHandle`, `StatusUi...`, dan `UiState...`
- **Dependency Container**: `AplikasiFanaPos`, `ContainerApp`, dan `DefaultContainerApp`
- **Navigasi & Routing**: Multi-page app murni menggunakan **Navigation Compose** (`DestinasiNavigasi`, `PetaNavigasi`, `HostNavigasi`)
- **Networking & Serialization**: Retrofit2 + `kotlinx.serialization` JSON (`retrofit2-kotlinx-serialization-converter`), OkHttp `AuthInterceptor`, dan `TokenAuthenticator` untuk refresh token otomatis
- **Database**: Menggunakan REST API + PostgreSQL (`0006_API_FanaPOS`), **tidak menggunakan Room Database** sesuai ketentuan SRS & Pedoman
- **Local File Storage**: Menyimpan gambar produk ke `filesDir/product_images` serta membuat, membuka, dan membagikan nota transaksi PDF melalui `FileProvider` (`LocalFileStorage`)

---

## Peran Pengguna (Role-Based Access Control)

1. **Pemilik UMKM (`Pemilik UMKM`)**
   - Akses penuh terhadap seluruh fitur: Kasir, Barang & Stok (CRUDS + ubah stok), Kelompok Barang/Kategori (CRUDS), Catatan Uang (CRUDS), Riwayat & Detail Transaksi (lihat, cetak/bagikan PDF, batalkan, hapus), dan Laporan Usaha.
2. **Kasir (`Kasir`)**
   - Terhubung ke akun pemilik melalui `owner_email` saat registrasi.
   - Akses dibatasi sesuai SRS: transaksi penjualan di menu Kasir, melihat daftar barang & stok, melihat riwayat nota, serta membuka/membagikan nota PDF (tanpa tombol tambah/ubah/hapus master data maupun catatan keuangan).

---

## Entitas Data Utama

1. `DataUser` (`id_user`, `nama_lengkap`, `nama_usaha`, `email`, `role`, `owner_id`)
2. `DataKategori` (`id_kategori`, `nama_kategori`, `deskripsi`, `jumlah_produk`)
3. `DataProduk` (`id_produk`, `id_kategori`, `kode_produk`, `nama_produk`, `harga`, `stok`, `satuan`, `gambar_path`)
4. `DataTransaksi` & `DataDetailTransaksi` (`id_transaksi`, `kode_transaksi`, `tanggal`, `total_harga`, `metode_bayar`, `status`, `jumlah_bayar`, `kembalian`, `items`)
5. `DataCatatanKeuangan` (`id_catatan`, `id_transaksi`, `jenis`, `jumlah`, `keterangan`, `tanggal`)

---

## Status Progress Fitur (CRUDS & SRS)

| No | Fitur / Modul | Status | Keterangan |
|---:|---|---|---|
| 1 | Registrasi, Login, JWT Access & Refresh Token | Selesai | `HalamanAuth`, `AuthViewModel`, `AuthInterceptor`, `TokenAuthenticator` |
| 2 | Role-Based UI (`Pemilik UMKM` & `Kasir`) | Selesai | Pembatasan aksi & navigasi berbasis `role` di UI & API |
| 3 | Menu Utama & Ringkasan Usaha | Selesai | `HalamanHome`, `HomeViewModel`, ringkasan hari ini/bulan ini, pull-to-refresh, stok menipis, & grid menu |
| 4 | Kelompok Barang / Kategori (CRUDS) | Selesai | `HalamanKategori`, `KategoriViewModel` (Create, Read, Update, Delete, Search) |
| 5 | Barang & Stok + Foto Lokal (CRUDS) | Selesai | `HalamanProduk`, `HalamanEntryProduk`, `HalamanDetailProduk`, `HalamanEditProduk` |
| 6 | Kasir / Transaksi Penjualan | Selesai | `HalamanKasir`, `KasirViewModel`, `Uang Pas` & nominal cepat (`Tunai`/`QRIS`/`Transfer`), kembalian besar, validasi stok |
| 7 | Riwayat & Detail Nota + Nota PDF (CRUDS) | Selesai | `HalamanRiwayat`, `HalamanDetailTransaksi`, `LocalFileStorage` (daftar PDF tersimpan, Open & Share) |
| 8 | Catatan Uang Masuk/Keluar (CRUDS) | Selesai | `HalamanKeuangan`, `HalamanEntryKeuangan`, `HalamanEditKeuangan` |
| 9 | Laporan Penjualan & Laba | Selesai | `HalamanLaporan`, `LaporanViewModel` (Hari Ini, 7 Hari, Bulan Ini, Semua) |
| 10 | Unit Testing MVVM & Mapping | Selesai | `MainDispatcherRule`, `FakeRepositories`, `MappingTest`, dan test ViewModel |

---

## Progress Pengembangan (Berdasarkan Riwayat Git Commit)

Berikut adalah linimasa pengembangan proyek **0006_FanaPOS** yang direkonstruksi secara riil berdasarkan riwayat git commit (dikelompokkan per tanggal pengerjaan):

📅 **22 Desember 2026 — Inisialisasi Proyek**
- **Setup Awal Proyek Android** ( `b8dfa51`, `35d2511` ): Inisialisasi proyek Jetpack Compose dengan Gradle Kotlin DSL, konfigurasi JVM daemon, dan penamaan proyek `0006_FanaPOS`.

📅 **23 Desember 2026 — Konfigurasi & Lapisan Data**
- **Konfigurasi Dependensi & Keamanan** ( `b9b26a4` ): Penambahan dependensi Compose Material 3, Navigation, Retrofit, OkHttp, Coil, `FileProvider`, dan tema dasar.
- **Lapisan Data, JWT & Penyimpanan Lokal** ( `ff9bce0` ): Implementasi model API, manajemen sesi JWT Access/Refresh Token, penyimpanan foto & nota PDF lokal, serta repositori jaringan.

📅 **24 Desember 2026 — MVVM, Layar Utama & Pengujian Awal**
- **ViewModel & Komponen UI** ( `e7d7ef8` ): Implementasi state management MVVM serta komponen antarmuka reusable.
- **Implementasi Layar Compose & Navigasi** ( `424251e` ): Pembangunan halaman Login/Register, Dashboard, Kasir, Produk & Kategori, Keuangan, Riwayat/Laporan, Navigation Graph, dan unit test awal.

📅 **25 Desember 2026 — Penyempurnaan Aksesibilitas & UI UMKM**
- **Tipografi, Kontras & Utilitas Format** ( `320d544`, `7a91520`, `31d64dd` ): Peningkatan ukuran teks ramah segala usia, warna kontras tinggi, formatter lokal Indonesia (`id-ID`), `ActionChipButton`, dan dialog konfirmasi hapus.
- **Redesign Menu Utama, Auth & Fitur Inti** ( `a0a00ac`, `5116265`, `b296a5f` ): Penyederhanaan label Login/Register, grid menu 2x2 beserta panduan pengguna cepat, serta penyempurnaan seluruh layar Kasir, Produk, Keuangan, dan Laporan.

📅 **26 Desember 2026 — Audit Bug, RBAC & Unit Test Regresi**
- **Perbaikan Jaringan, PDF & Pencarian** ( `88b6dae`, `e9809db` ): Penyesuaian ukuran/pemotongan teks nota PDF, `AuthInterceptor` dinamis, debounce pencarian 300ms, dan sinkronisasi keranjang kasir.
- **Validasi Form, RBAC & Regresi Test** ( `7ae6bbf`, `b94f094`, `782dd61` ): Pengamanan input dialog saat error, pembatasan akses role `Kasir` di UI, penanganan error share PDF, serta penambahan unit test regresi.

📅 **28 Desember 2026 — Penyelarasan Struktur Materi Perkuliahan & Pedoman**
- **Migrasi Dependensi & Resource** ( `fe47b6c`, `449f315` ): Migrasi ke `kotlinx-serialization` + `retrofit2-kotlinx-serialization-converter`, konfigurasi `AplikasiFanaPos`, `dimens.xml`, dan `strings.xml`.
- **Paket `modeldata`, `apiservice` & `repositori`** ( `a522a4c`, `5bceb86`, `83af7d4`, `41b9a3b`, `0d0e642` ): Penataan ulang model data + mapper (`UiState...`, `Detail...`), `ServiceApiFanaPos`, `AuthInterceptor`, `TokenAuthenticator`, `SessionManager`, `LocalFileStorage`, dan `ContainerApp`/`DefaultContainerApp`.
- **Navigasi & ViewModel Standar Kuliah** ( `0a3267b`, `61c7499`, `27322b6` ): Pemetaan 15 rute lewat `DestinasiNavigasi` serta penyusunan ViewModel + `PenyediaViewModel.Factory` dan `SavedStateHandle`.
- **Layar Jetpack Compose (`Halaman...`) & Routing** ( `d7ae214`, `40cad38`, `57b7ce7`, `ff85da4`, `159394b` ): Implementasi seluruh layar `HalamanAuth`, `HalamanHome`, `HalamanKasir`, `HalamanKategori`, `HalamanProduk`/`Entry`/`Detail`/`Edit`, `HalamanKeuangan`/`Entry`/`Edit`, `HalamanRiwayat`/`DetailTransaksi`, `HalamanLaporan`, serta `HostNavigasi` di `PetaNavigasi`.
- **Unit Test, Dokumentasi & Perbaikan Tampilan Awal** ( `fe8b9bd`, `2a38dfa`, `9d3d494` ): Penambahan `MainDispatcherRule`, `FakeRepositories`, test ViewModel & mapping, dokumentasi `README.md`, serta perbaikan `SplashScreen` & `Surface` root di `MainActivity`.

📅 **29 Desember 2026 — Sistem Desain UI (6 Prinsip UX) & Audit CRUD/Validasi**
- **Sistem Desain, Spacing, Type Scale & Semantic Color** ( `7d2438d`, `a24cee4` ): Pembuatan token `FanaSpacing` grid 4dp/8dp (`Spacing.kt`), Type Scale dengan angka tabular (`Type.kt`), `FanaSemanticColors` (`Color.kt`), `StatusBadge`, `ThumbZoneBottomBar`, animasi `pressScale`, dan `FanaStateTransition`.
- **Visual Hierarchy, Thumb Zone & Validasi Halaman Inti** ( `ce21e04`, `ab7940e` ): Penerapan Hero Card `Penjualan Hari Ini` & saldo kas, `ThumbZoneBottomBar` untuk aksi utama satu tangan, `imePadding()`, validasi form inline (`isError` & `supportingText`), serta umpan balik haptik di seluruh layar.
- **Audit Validasi, Unit Test CRUD & Dokumentasi Progress** ( `57d3f51`, `05f3b82` ): Penambahan `ValidationAndCrudViewModelTest` (total 22 unit test lulus), pengujian CRUD & validasi langsung pada emulator, serta pembaruan linimasa progress di `README.md`.
- **Konfigurasi Endpoint Lokal Tanpa Server Eksternal** ( `1debad7`, `c419e35`, `a4e64be` ): Penghapusan referensi server eksternal dan penyelarasan `BASE_URL`, `network_security_config.xml`, serta pembaruan dokumentasi setup lokal.

📅 **30 Desember 2026 — Sistem Desain Visual, Font UX, Login Ringkas & Audit Toko Faza**
- **Tipografi Plus Jakarta Sans & Komponen Modern** ( `8a48629` ): Penerapan font `Plus Jakarta Sans` (`res/font/`), penyesuaian skema warna emerald WCAG AA, dan penyeragaman kartu datar tanpa bayangan berlebih.
- **Dashboard Kasir Modular Ramah Segala Usia** ( `4c7b788` ): Perombakan `HalamanHome` dengan zona ringkasan emerald, dock aksi kasir cepat, serta kartu modular (meter arus kas, meter stok, grafik mini 4 kolom, daftar restok & nota) dengan label jelas tanpa pertanyaan.
- **Login Simpel Tanpa Alamat Server & Fallback Lokal Otomatis** ( `9ec923f` ): Penghapusan pengaturan server dari halaman depan Login serta penambahan `localFallbackInterceptor` (`localhost:3001` via `adb reverse` dengan fallback otomatis ke `10.0.2.2:3001`).
- **Penyelarasan Seluruh Layar & Audit Akhir** ( `99dbd78`, `89da4a5` ): Penyeragaman tampilan datar di Kasir, Barang & Stok, Kelompok Barang, Catatan Uang, Daftar Nota, dan Laporan Usaha, diikuti pengujian CRUDS, RBAC, validasi, unit test, serta data dummy `Toko Faza`.
- **Perbaikan UX UMKM, Aksesibilitas WCAG AA & Penyeragaman Seluruh Layar** ( `4cea5f4`, `8ad593e`, `de205e3`, `ca4645f` ):
  - Upgrade token warna kontras WCAG AA (`Color.kt`), `StatusBadge` berikon semantik, dan komponen ramah pembesaran font (`defaultMinSize(minHeight = 48.dp)`, `maxLines = 2`).
  - Redesign `HalamanHome` satu tangan untuk pemilik UMKM: ringkasan hari ini (pembeli & rata-rata belanja), baris peringatan stok langsung di bawah header, pull-to-refresh, menu profil (Panduan & Keluar), grid 1 bagian, rumus `Uang Masuk - Uang Keluar = Untung Bulan Ini`, dan penjualan terakhir ringkas.
  - Perbaikan `HalamanKasir`: total belanja selalu terlihat, tombol `-`/`+`/aksi minimal `48dp`, tombol `Uang Pas` & nominal cepat, serta tampilan **Uang Kembali** berukuran besar.
  - Pemindahan daftar file nota PDF tersimpan ke `HalamanRiwayat`, penghapusan warna hardcode di `HalamanLaporan` & `HalamanAuth`, tombol aksi `48dp` di `HalamanKategori`, serta pesan error/kosong yang menjelaskan langkah berikutnya.

---

## Cara Menjalankan

1. Jalankan backend `0006_API_FanaPOS` secara lokal di laptop (`npm run db:seed` untuk mengisi data dummy **Toko Faza**, lalu `npm start` pada port `3001`).
2. Untuk pengujian melalui HP fisik via kabel USB (atau emulator dengan forwarding lokal), jalankan `adb reverse tcp:3001 tcp:3001`; aplikasi akan memakai `http://localhost:3001/api/` dan otomatis beralih ke `http://10.0.2.2:3001/api/` pada emulator standar.
3. Buka folder `0006_FanaPOS` menggunakan Android Studio lalu jalankan aplikasi atau masuk dengan akun dummy **Toko Faza** (`owner@fanapos.local` / `password123` atau `kasir@fanapos.local` / `password123`).
4. Jalankan unit test dengan perintah:
   ```powershell
   .\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
   ```
