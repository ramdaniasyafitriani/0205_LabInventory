# LabInventory

**Aplikasi Manajemen Inventaris dan Peminjaman Alat Laboratorium Berbasis Android**

| | |
|---|---|
| **Nama Lengkap** | Ramdania Syafitriani |
| **NIM** | 20240140205 |
| **Kelas** | A |
| **Mata Kuliah** | Pemrograman Aplikasi Mobile (PAM) |
| **Program Studi** | Teknologi Informasi, Fakultas Teknik, UMY |

---

## 1. Deskripsi Singkat

LabInventory adalah aplikasi Android untuk mendigitalisasi pengelolaan inventaris dan peminjaman alat laboratorium kampus. Aplikasi menghubungkan **Mahasiswa** (peminjam) dan **Admin/Asisten Lab** (pengelola) dalam satu alur: pengajuan pinjam → verifikasi → serah terima dengan foto bukti kondisi → pengembalian, dilengkapi notifikasi dan pengingat jatuh tempo.

## 2. Teknologi yang Digunakan

- **Klien Android:** Kotlin, Jetpack Compose (Material 3), MVVM + Repository Pattern, Navigation Compose
- **Jaringan:** Retrofit 2, OkHttp 3, Coil
- **Autentikasi:** JWT (Access Token & Refresh Token) + Role-Based Authorization, disimpan di Preferences DataStore
- **Backend & Data:** REST API + basis data relasional (MySQL/PostgreSQL), File Storage untuk foto bukti kondisi alat
- **5 Entitas Utama:** Users, LabCategories, Equipments, Borrowings, Notifications (CRUDS)

## 3. Progress Mingguan (Weekly Progress)

### 📅 Minggu ke-1

Belum ada progres.

### 📅 Minggu ke-2

**Jumat, 20 November 2026**

- **Aktivitas:** Penyusunan dokumen Software Requirement Specification (SRS) berdasarkan standar IEEE 830-1998:
  - **Bab 1 (Introduction):** tujuan pengembangan LabInventory, konvensi dokumen (kode REQ/NFR dan tingkat prioritas), target pembaca, cakupan proyek (Project Scope), referensi, serta daftar akronim dan singkatan.
  - **Bab 2 (Overall Description):** perspektif produk (arsitektur klien–server: aplikasi Android, REST API, basis data & File Storage), 7 klaster fitur utama, kelas pengguna (Mahasiswa dan Admin/Asisten Lab), lingkungan operasi (minimal Android 8.0 / API 26), batasan desain & implementasi, dokumentasi pengguna, serta asumsi dan ketergantungan.
- **Output:** Draf dokumen SRS Bab 1 dan Bab 2.
- **Status:** Selesai.

### 📅 Minggu ke-3

**Sabtu, 28 November 2026**

- **Aktivitas:** Melanjutkan dan melengkapi dokumen SRS:
  - **Bab 3 (System Features):** perumusan 33 kebutuhan fungsional (REQ-1 s.d. REQ-33) untuk 6 fitur — autentikasi JWT & RBAC, manajemen kategori alat, master inventaris & stok, transaksi peminjaman/pengembalian beserta foto bukti fisik, notifikasi in-app (badge counter, banner H-1/overdue, direct navigation), dan dashboard berbasis peran.
  - **Bab 4 (External Interface Requirements):** rancangan antarmuka (palet warna Material 3, komponen Compose, daftar layar utama), antarmuka perangkat keras, perangkat lunak, dan komunikasi (format respons JSON, multipart upload maks. 2 MB, kode status HTTP).
  - **Bab 5 (Nonfunctional Requirements):** 12 kebutuhan non-fungsional (NFR-1 s.d. NFR-12) meliputi kinerja, keselamatan data, keamanan (hash kata sandi, proteksi JWT, validasi RBAC ganda), dan atribut kualitas.
  - **Bab 6 (Other Requirements):** ERD dan kamus data 5 entitas (Users, LabCategories, Equipments, Borrowings, Notifications).
  - **Appendix:** glosarium, Use Case Diagram, Activity Diagram (login & pemisahan dashboard, alur notifikasi), Sequence Diagram (pengajuan pinjam & unggah foto bukti), Diagram Arsitektur Sistem, serta daftar isu & rencana pengembangan (QR Code scanner, push notification FCM, pengingat WhatsApp/Email, mode offline Room).
- **Output:** Dokumen SRS LabInventory v0.1 lengkap (Bab 1–6 + Appendix A–C).
- **Status:** Selesai.

### 📅 Minggu ke-4


**Sabtu, 5 Desember 2026**

- **Aktivitas:** Revisi dokumen Software Requirement Specification (SRS) LabInventory: perbaikan dan penyempurnaan isi dokumen (Bab 1–6 dan Appendix) agar sesuai dengan rancangan sistem terkini serta ketentuan penulisan SRS.
- **Output:** Dokumen SRS LabInventory hasil revisi (v0.2).
- **Status:** Selesai.

### 📅 Minggu ke-5

**Jumat, 11 Desember 2026**

- **Aktivitas:** Memulai pengembangan **backend REST API** LabInventory (repository `LabInventory-backend`, branch `backend`) dengan struktur berlapis di folder `src/`:
  - **Config:** koneksi basis data (`db.js`) dan konfigurasi JWT (`jwt.js`).
  - **Models:** `userModel`, `categoryModel`, `equipmentModel`, `borrowingModel`, dan `notificationModel` sesuai 5 entitas pada SRS.
  - **Controllers:** `authController`, `categoryController`, `equipmentController`, `borrowingController`, dan `notificationController`.
  - **Routes:** `authRoutes`, `categoryRoutes`, `equipmentRoutes`, `borrowingRoutes`, dan `notificationRoutes`.
  - **Middlewares:** `authMiddleware` (verifikasi JWT), `rbacMiddleware` (otorisasi berbasis peran Mahasiswa/Admin), dan `uploadMiddleware` (unggah foto bukti kondisi alat).
  - **Services:** lapisan logika bisnis: `authService`, `categoryService`, `equipmentService`, `borrowingService`, dan `notificationService`.
  - **Utils:** `validationHelper` untuk validasi input.
  - **Entry point & pendukung:** `app.js` (inisialisasi server), folder `uploads/` (penyimpanan foto bukti), `seed.js` (data awal), konfigurasi `.env`, dan `package.json`.
- **Aktivitas (Android):** Setup proyek aplikasi Android LabInventory di Android Studio dan konfigurasi dependensi pada `build.gradle.kts` (module `:app`) serta version catalog `gradle/libs.versions.toml`:
  - **UI:** Jetpack Compose (UI, Graphics, Tooling Preview), Material 3, dan Material Icons Extended.
  - **Arsitektur & navigasi:** Navigation Compose dan Lifecycle ViewModel Compose (MVVM).
  - **Penyimpanan sesi:** Preferences DataStore untuk menyimpan sesi dan token JWT (tanpa Room).
  - **Jaringan:** Retrofit 2 dengan konverter Gson, OkHttp, dan logging interceptor.
  - **Gambar:** Coil Compose untuk menampilkan gambar alat dan foto bukti kondisi fisik.
  - Commit: "Menambahkan gradle/libs.versions.toml dengan konfigurasi versi dependencies dan plugins".
- **Output:** Kerangka backend REST API lengkap (config, models, controllers, routes, middlewares, services, utils, seeder) dan setup awal proyek Android beserta dependensinya.
- **Status:** Backend REST API selesai; aplikasi Android dalam pengerjaan.


