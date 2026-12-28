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
| 3 | Menu Utama & Ringkasan Usaha | Selesai | `HalamanHome`, `HomeViewModel`, tombol 2x2 ramah segala usia |
| 4 | Kelompok Barang / Kategori (CRUDS) | Selesai | `HalamanKategori`, `KategoriViewModel` (Create, Read, Update, Delete, Search) |
| 5 | Barang & Stok + Foto Lokal (CRUDS) | Selesai | `HalamanProduk`, `HalamanEntryProduk`, `HalamanDetailProduk`, `HalamanEditProduk` |
| 6 | Kasir / Transaksi Penjualan | Selesai | `HalamanKasir`, `KasirViewModel`, nominal tunai cepat & QRIS, validasi stok |
| 7 | Riwayat & Detail Nota + Nota PDF (CRUDS) | Selesai | `HalamanRiwayat`, `HalamanDetailTransaksi`, `LocalFileStorage` (PDF Open & Share) |
| 8 | Catatan Uang Masuk/Keluar (CRUDS) | Selesai | `HalamanKeuangan`, `HalamanEntryKeuangan`, `HalamanEditKeuangan` |
| 9 | Laporan Penjualan & Laba | Selesai | `HalamanLaporan`, `LaporanViewModel` (Hari Ini, 7 Hari, Bulan Ini, Semua) |
| 10 | Unit Testing MVVM & Mapping | Selesai | `MainDispatcherRule`, `FakeRepositories`, `MappingTest`, dan test ViewModel |

---

## Cara Menjalankan

1. Jalankan backend `0006_API_FanaPOS` (lokal di port `3000` atau URL server yang aktif).
2. Buka folder `0006_FanaPOS` menggunakan Android Studio.
3. Pada layar Login, tekan **Pengaturan Alamat Server** jika perlu memilih endpoint:
   - Emulator lokal: `http://10.0.2.2:3000/api/`
   - Server HTTPS: `https://fana.tail1072f2.ts.net:8443/api/`
4. Jalankan unit test dengan perintah:
   ```powershell
   .\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
   ```
