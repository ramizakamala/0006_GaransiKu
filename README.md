# GaransiKu

Aplikasi Android untuk mencatat produk elektronik yang dimiliki, memantau masa garansi, dan menyimpan riwayat servis beserta dokumen pembeliannya.

| | |
|---|---|
| Nama | Ramiza Kamala Tatsuru |
| NIM | 20220140006 |
| Kelas | C |
| Program Studi | Teknologi Informasi |
| Mata Kuliah | Pengembangan Aplikasi Mobile |
| Universitas | Universitas Muhammadiyah Yogyakarta |

## 1. Deskripsi Aplikasi

GaransiKu membantu pengguna mencatat produk elektronik yang dimiliki beserta nomor seri, tanggal pembelian, dan durasi garansi. Aplikasi menghitung tanggal berakhir garansi, menampilkan produk yang garansinya segera berakhir, menyimpan salinan nota pembelian atau kartu garansi, serta mencatat riwayat servis tiap produk.

Aplikasi terdiri atas dua bagian yang dipisahkan menjadi dua repositori:

- **Mobile** (repositori ini): aplikasi Android berbasis Kotlin dan Jetpack Compose.
- **API**: layanan backend Laravel beserta basis data MySQL, berada pada repositori `0006_API_GaransiKu`.

Dokumen kebutuhan perangkat lunak tersedia pada folder [`doc`](doc/GaransiKu_SRS_0006.pdf).

## 2. Teknologi

| Bagian | Teknologi |
|---|---|
| Aplikasi Android | Kotlin, Jetpack Compose, Navigation Compose, MVVM, Retrofit, Coil |
| Layanan REST API | PHP 8.2, Laravel 11, autentikasi JWT |
| Basis data | MySQL 8.0 |

## 3. Daftar Fitur

| No | Fitur | Keterangan | Status |
|---|---|---|---|
| 1 | Autentikasi | Pendaftaran akun, masuk, dan pembaruan access token | Selesai |
| 2 | Otorisasi peran | Peran pengguna dan admin, pembatasan menu dan endpoint | Selesai |
| 3 | Pengelolaan kategori produk | CRUDS kategori, khusus admin | Selesai |
| 4 | Pengelolaan produk | CRUDS produk beserta pencarian dan penyaringan | Selesai |
| 5 | Dokumen garansi | Penyimpanan, pembacaan, dan penghapusan berkas nota, kartu garansi, sertifikat, atau dokumen lainnya | Selesai |
| 6 | Riwayat servis | Pencatatan, perubahan, dan pencarian riwayat servis | Selesai |
| 7 | Status masa garansi | Perhitungan sisa masa garansi dan penanda produk yang segera berakhir | Selesai |
| 8 | Pengelolaan akun | Daftar akun, perubahan peran, dan penghapusan akun, khusus admin | Selesai |

Keterangan status: **Belum**, **Proses**, **Selesai**.

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek GaransiKu yang direkonstruksi secara riil berdasarkan riwayat git commit pada 0006_GaransiKu (Mobile) dan 0006_API_GaransiKu (API), mulai dari pertemuan 9 hingga pertemuan 16 sesuai pedoman Bagian C. Presentasi project dijadwalkan mulai 4 Januari 2027 sehingga implementasi aplikasi Android dilanjutkan pada pertemuan 15.

📅 Pertemuan 9 (17 – 23 Nov 2026) — 0006_GaransiKu

Repositori belum memuat commit pada pertemuan ini; penyiapan judul dan penyusunan dokumen kebutuhan berlangsung sebelum repositori diinisialisasi.

📅 Pertemuan 10 (24 – 30 Nov 2026) — 0006_GaransiKu

- **Penempatan Dokumen Perancangan** (`3acb520`): Menyusun dokumen SRS versi 0.2 beserta diagram hubungan antar-entitas dan diagram use case, kemudian menempatkan berkas PDF-nya pada folder `doc`.
- **Struktur Repositori dan README** (`e209653`): Membuat README yang memuat deskripsi aplikasi, teknologi yang dipakai, daftar fitur beserta statusnya, dan format catatan progress mingguan.
- **Diagram Aktivitas per Fitur** (`4720e78`): Menambahkan delapan diagram aktivitas pada Lampiran B.4 dokumen SRS beserta rujukannya pada setiap fitur di Bab 3, lalu memperbarui berkas PDF di folder `doc`.
- **Penyesuaian Mekanisme Autentikasi** (`037c57d`): Menyesuaikan SRS menjadi versi 0.3 — access token tanpa masa berlaku, refresh token per sesi yang dicabut saat keluar, kolom `refresh_token` pada tabel akun, serta pembaruan diagram hubungan antar-entitas dan diagram aktivitas autentikasi.
- **Penyesuaian Penamaan Berkas dan Versi Dokumen** (`2e38c17`, `7e15720`): Mengubah nama berkas dokumen menjadi `GaransiKu_SRS_0006.pdf`, lalu memperbarui isi dokumen menjadi versi 0.4 beserta kamus data.

📅 Pertemuan 11 (1 – 7 Des 2026) — 0006_API_GaransiKu

- **Inisialisasi Kerangka Layanan** (`489e87e`, `a6f0ce3`, `93b180f`, `faa07c5`): Membuat proyek Laravel 11, menambahkan pustaka firebase/php-jwt, dan mengatur konfigurasi lingkungan serta koneksi basis data.
- **Skema Basis Data** (`49f3a7e`, `c86f125`, `8aafb28`, `6ee2445`, `9f7c94a`): Lima migrasi tabel akun, kategori_produk, produk, dokumen, dan riwayat_servis beserta kunci tamu dan indeks.
- **Model Data** (`0fdc985`, `02d83c7`, `646288c`, `71bb741`, `45dea5a`): Pembuatan model Akun, KategoriProduk, Produk dengan status masa garansi, Dokumen, dan RiwayatServis.

📅 Pertemuan 12 (8 – 14 Des 2026) — 0006_API_GaransiKu

- **Autentikasi JWT** (`e2881aa`, `4c13774`): Layanan JwtService menerbitkan access token HS256 tanpa masa berlaku dan refresh token per sesi yang disimpan sebagai hash serta dicabut saat keluar; middleware ApiAuth memeriksa keabsahan sesi.
- **Otorisasi Peran** (`f829afb`, `b415880`): Middleware EnsureRole membatasi endpoint pengguna dan admin, dilengkapi pendaftaran rute api dan penanganan galat.

📅 Pertemuan 13 (15 – 21 Des 2026) — 0006_API_GaransiKu

- **Endpoint Autentikasi dan Profil** (`78aec78`, `1fc8643`): Pendaftaran, masuk, penyegaran token, keluar, serta pembacaan dan perubahan profil.
- **Endpoint Kategori dan Produk** (`1fe76ef`, `a541ed7`): CRUDS kategori, CRUDS produk dengan pencarian dan penyaringan status, serta perhitungan tanggal berakhir garansi.

📅 Pertemuan 14 (22 – 28 Des 2026) — 0006_API_GaransiKu

- **Endpoint Dokumen, Riwayat Servis, dan Akun** (`128bb00`, `1973517`, `31c4314`): CRUDS dokumen garansi, CRUDS riwayat servis dengan pencarian dan penyaringan status, serta pengelolaan akun oleh admin.
- **Data Awal dan Dokumentasi** (`3a9ca3b`, `4dc2dd7`, `c4cb400`, `cbbf48f`, `4e710c7`, `7ca5b25`): Seeder dua akun demo dan empat kategori, README berisi daftar endpoint dan cara menjalankan layanan, serta catatan progress mingguan.

📅 Pertemuan 15 (29 Des 2026 – 3 Jan 2027) — 0006_GaransiKu

- **Komponen Antarmuka dan Rute Navigasi** (`078d8ac`): Komponen masukan berupa dropdown pilihan, lencana status, baris informasi, dan judul bagian, serta penetapan rute navigasi aplikasi.
- **Halaman Beranda** (`a210fe0`): Ringkasan jumlah produk aktif, produk yang garansinya segera berakhir, dan produk yang telah berakhir, daftar produk mendesak, serta ringkasan kategori dan akun bagi administrator.
- **Pengelolaan Produk** (`264c603`): Daftar produk dengan pencarian dan penyaringan status garansi, formulir penambahan dan perubahan produk beserta validasi tanggal dan durasi garansi.
- **Detail Produk** (`c739a29`): Rincian produk beserta status masa garansi, pengelolaan dokumen nota atau kartu garansi, dan penampilan riwayat servis tiap produk.
- **Riwayat Servis** (`9e8c3d5`): Daftar riwayat servis seluruh produk dengan pencarian dan penyaringan status, serta formulir pencatatan dan perubahan servis.
- **Pengelolaan Kategori dan Akun** (`7425ae7`): Halaman kategori produk dan halaman akun khusus administrator untuk perubahan peran dan penghapusan akun.
- **Profil dan Navigasi per Peran** (`62feefc`): Halaman profil dengan perubahan nama dan foto profil serta keluar sesi, penyedia ViewModel untuk seluruh halaman, navigasi bilah bawah yang berbeda antara pengguna dan administrator, dan penyesuaian skema warna.
- **Penyimpanan Berkas Aplikasi** (`6b64a27`): Penyalinan berkas pilihan pengguna dari penyimpanan perangkat ke empat direktori internal aplikasi, yaitu dokumen, produk, servis, dan profil, dengan batas ukuran 5 MB serta pemeriksaan jenis berkas, ditambah pilihan jenis dokumen lainnya pada basis data dan validasi permintaan.
- **Foto Produk dan Ringkasan Data** (`5cd4ef9`): Isian foto produk pada formulir produk, ringkasan jumlah dokumen dan riwayat servis pada kartu produk, serta arahan menambah produk pertama ketika daftar produk belum berisi data.
- **Foto Bukti Servis** (`a193fe8`): Isian foto bukti pada formulir riwayat servis beserta penyalinan berkasnya ke penyimpanan internal aplikasi.
- **Tanggal Pendaftaran dan Foto Profil** (`bcea4ae`): Penampilan tanggal pendaftaran akun pada daftar akun administrator serta pemilihan foto profil dari penyimpanan perangkat dengan avatar berbentuk bulat.
- **Pemilihan Tanggal Pembelian** (`76de6f0`): Pengisian tanggal pembelian pada formulir produk diubah dari pengetikan manual menjadi pemilihan melalui dialog kalender, dengan nilai disimpan dalam format yyyy-MM-dd dan ditampilkan dalam format dd-MM-yyyy.
- **Pemilihan Tanggal Servis** (`99e1f45`): Pengisian tanggal servis pada formulir riwayat servis diubah menjadi pemilihan melalui dialog kalender dengan penyimpanan tetap memakai format yyyy-MM-dd.

Seluruh halaman pada pertemuan ini diuji pada emulator Android 15 dengan layanan API dan basis data berjalan: masuk sebagai pengguna menampilkan Beranda, Produk, Servis, dan Profil; masuk sebagai administrator menampilkan Beranda, Kategori, Akun, dan Profil; penambahan produk melalui formulir tersimpan pada basis data dan langsung tampil pada daftar dengan status garansi yang sesuai. Pengujian berikutnya mencakup penambahan produk beserta foto, penyimpanan dokumen melalui pemilihan berkas dengan pilihan jenis dokumen termasuk lainnya, pembacaan salinan berkas dari penyimpanan internal aplikasi, penghapusan dokumen yang diikuti penghapusan salinan berkasnya, pesan ketika berkas tidak lagi ditemukan, pencatatan riwayat servis beserta foto bukti, pemilihan foto profil, penolakan berkas yang melebihi 5 MB, dan pemilihan tanggal melalui dialog kalender pada kedua formulir. Seluruh pengujian tersebut dijalankan pada emulator dengan layanan API dan basis data berjalan.
