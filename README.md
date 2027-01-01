# GameVault — Aplikasi Jurnal dan Manajemen Koleksi Game

Aplikasi mobile Android berbasis murni **Jetpack Compose** dan arsitektur **MVVM** yang terhubung ke REST API **MySQL (XAMPP)** untuk mencatat koleksi dan jurnal bermain video game.

## Informasi Repositori
- **Mobile Repository:** `0281_GameVault`
- **API Repository:** `0281_API_GameVault`
- **Tech Stack:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel, Retrofit, OkHttp, Preferences DataStore, Android Keystore

---

## Status Fitur (Feature Checklist)
- [x] Fitur 1 — Autentikasi & Otorisasi JWT (`Login`, `Register`, `Single-Flight Refresh Token Rotation`, `Logout`, *Role-Based UI*)
- [x] Fitur 2 — CRUDS 1: Manajemen Pengguna & Profil (`users`)
- [x] Fitur 3 — CRUDS 2: Manajemen Data Master Genre (`genres`)
- [x] Fitur 4 — CRUDS 3: Manajemen Katalog Judul Game (`games`)
- [x] Fitur 5 — CRUDS 4: Manajemen Jurnal & Review Bermain (`journals`)
- [x] Fitur 6 — CRUDS 5: Manajemen File Rekap Jurnal Lokal `.txt` (*Simpan & Baca File Lokal*)

---

## Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi mobile **GameVault** berdasarkan riwayat git commit:

### 📅 Pertemuan 10 (Minggu 1 — 26 November 2026)
- **Inisialisasi & Setup Proyek** (`afce38a`, `1a60f8d`): Initial commit proyek Android Studio (Jetpack Compose, Minimum SDK API 26), konfigurasi Gradle, serta penambahan izin akses internet dan `usesCleartextTraffic` untuk pengujian API lokal.
- **Pondasi Arsitektur MVVM** (`7af179a`): Penyiapan struktur paket `data`, `presentation` (`components`, `navigation`, `screens`, `viewmodel`), `utils`, kelas `UiState` dasar, serta konfigurasi `BASE_URL` emulator.

### 📅 Pertemuan 11 (Minggu 2 — 3 Desember 2026)
- **Konfigurasi Dependensi & Layer Jaringan Auth**: Penambahan dependensi Retrofit, OkHttp, Gson, Navigation Compose, Preferences DataStore, serta pembuatan `AuthModels.kt`, `AuthApiService.kt`, dan `ApiClient.kt` menuju REST API MySQL (`10.0.2.2:3000`).
- **Keamanan & Penyimpanan Sesi** (`1dc065b`, `5d69381`): Implementasi enkripsi AES-GCM berbasis Android Keystore (`TokenCryptoManager.kt`) dan penyimpanan *access token* serta *refresh token* terenkripsi pada Preferences DataStore (`SessionManager.kt`).
- **Layer Data & State Management Auth** (`d82f8eb`, `93ea2f4`): Implementasi `AuthRepository.kt` dan `AuthViewModel.kt` untuk registrasi akun Gamer, login, verifikasi sesi aktif (`GET /api/users/me`), pembaruan token otomatis (*refresh token rotation*) saat HTTP 401, dan logout.
- **Antarmuka Jetpack Compose & Navigasi** (`3f1e2ff`, `418dc70`, `29d4042`, `da9cc8c`, `93be0f1`, `1dc389f`): Pembuatan layar `SplashScreen`, `LoginScreen`, `RegisterScreen`, `DashboardScreen` (*Role-Based UI* Admin dan Gamer dengan dialog konfirmasi logout), perutean `AppNavigation`, dan integrasi pada `MainActivity`.

### 📅 Pertemuan 12 (Minggu 3 — 10 Desember 2026)
- **Konfigurasi Dependensi, Resource Values & Perapian Struktur** (`6f9b0a1`): Penambahan dependensi `material-icons-extended`, pemusatan teks dan dimensi antarmuka ke `res/values/` (`strings.xml`, `dimens.xml`, `colors.xml`), serta penghapusan paket `presentation` kosong yang tumpang tindih dengan struktur paket `ui/`.
- **Penyelarasan Jaringan JWT & Single-Flight Refresh** (`81c6fc0`, `177a339`): Penyesuaian DTO dan `AuthRepository` ke format respons JSON standar SRS Final v1.3 (`ApiResponse<T>`), penambahan `AuthInterceptor` dan `TokenAuthenticator` (*Single-Flight Lock*, maksimal 1x retry), pembersihan sesi otomatis saat dekripsi Android Keystore gagal, serta penghapusan log token sensitif pada `ApiClient.kt`.
- **Komponen Global & Penyelarasan Autentikasi UI** (`f3d5236`, `d402870`): Pembuatan komponen Jetpack Compose *reusable* (`LoadingStateView`, `EmptyStateView`, `ErrorStateView`, `AppSearchBar`, `ConfirmDialog`), penerapan validasi kata sandi minimal 8 karakter, serta penanganan kondisi *offline* pada `SplashScreen`.
- **Fondasi Modul Profil Saya & Navigasi** (`e526866`): Implementasi `ProfileViewModel` dan `ProfileScreen` untuk melihat serta memperbarui profil akun (`GET/PUT /api/users/me`) dengan pengalihan login ulang otomatis saat kata sandi diubah, terintegrasi pada `DashboardScreen`, `AppNavigation`, dan `MainActivity`.

### 📅 Pertemuan 13 (Minggu 4 — 16 Desember 2026)
- **Global Session Redirect & Resource Values CRUDS 1–3** (`c8f87c7`): Penambahan event sesi berakhir global pada `SessionManager` dan `TokenAuthenticator` untuk pengalihan otomatis ke layar Login saat refresh token gagal (REQ-8), serta pemusatan seluruh label, pesan validasi, dan dimensi CRUDS 1–3 pada `res/values/strings.xml` dan `dimens.xml`.
- **Layer Jaringan & Repository CRUDS 1–3** (`0488275`, `68ee569`): Pembuatan DTO (`CatalogModels.kt`), endpoint Retrofit (`UserApiService`, `GenreApiService`, `GameApiService`), pendaftaran layanan pada `ApiClient`, serta implementasi `RepositoryHelper`, `UserRepository`, `GenreRepository`, dan `GameRepository`.
- **CRUDS 1 Manajemen Pengguna Admin** (`7a63350`): Implementasi `UserViewModel` dan layar Compose (`UserListScreen`, `UserDetailScreen`, `UserFormScreen`) dengan pencarian akun, pemilihan peran Admin/Gamer, proteksi akun aktif sendiri, serta `ConfirmDialog` peringatan penghapusan permanen (*CASCADE*).
- **CRUDS 2 Manajemen Data Master Genre** (`233a265`): Implementasi `GenreViewModel` dan layar Compose (`GenreListScreen`, `GenreDetailScreen`, `GenreFormScreen`) dengan *Role-Based UI* (Admin CRUDS penuh; Gamer baca, detail, dan cari).
- **CRUDS 3 Manajemen Katalog Judul Game** (`8bd0b36`): Implementasi `GameViewModel` dan layar Compose (`GameListScreen`, `GameDetailScreen`, `GameFormScreen`) dengan pencarian judul/platform, filter *chip* berdasarkan genre, *dropdown* genre, dan validasi dinamis tahun rilis (`1970` s.d. tahun berjalan + 1).
- **Integrasi Dashboard & Navigasi Penuh** (`658b4a7`): Penautan seluruh menu CRUDS 1–3 pada `DashboardScreen` serta pendaftaran rute dan pemantau *global session expired* pada `AppNavigation`.

### 📅 Pertemuan 14 (Minggu 5 — 25 Desember 2026)
- **Validator & Resource Values CRUDS 4–5** (`0182832`): Penambahan `JournalValidator.kt` (validasi tanggal kalender & input jurnal) dan `LocalFileValidator.kt` (pencegahan nama ilegal & *path traversal*), serta pemusatan seluruh teks antarmuka dan pesan validasi CRUDS 4–5 pada `res/values/strings.xml`.
- **Layer Jaringan & Repository CRUDS 4** (`ee8445d`): Pembuatan DTO (`JournalModels.kt`), endpoint Retrofit (`JournalApiService.kt`), pendaftaran layanan pada `ApiClient.kt`, serta implementasi `JournalRepository.kt` untuk operasi `journals`.
- **Repository CRUDS 5 File Rekap Lokal `.txt`** (`ffa1987`): Implementasi `LocalJournalFileRepository.kt` untuk penyimpanan, pembacaan, penyuntingan, dan penghapusan berkas rekap jurnal `.txt` secara luring yang terisolasi per akun pengguna.
- **CRUDS 4 Jurnal & Review Bermain** (`30f0068`): Implementasi `JournalViewModel` dan layar Compose (`JournalListScreen`, `JournalDetailScreen`, `JournalFormScreen` pada `JournalScreens.kt`) dengan pencarian, filter *chip* status bermain, ekspor rekap `.txt`, serta mode pantau dan moderasi hapus bagi Admin.
- **CRUDS 5 UI Arsip & Pembaca-Editor File Lokal** (`cdf4da2`): Implementasi `LocalFileViewModel` dan layar Compose (`LocalFileListScreen`, `LocalFileReaderEditScreen` pada `LocalFileScreens.kt`) khusus Gamer untuk mengelola berkas rekap `.txt` secara luring.
- **Pembaruan UI Tahap 1 Tanpa Hardcode** (`9f5096c`): Pembaruan palet warna `colors.xml` dan dimensi `dimens.xml` (`gv_*`) tanpa mengubah `ui/theme/`, penyempurnaan komponen global pada `CommonComponents.kt` (`StatusPillBadge`, `PlayStatusBadge`, `RatingStarsRow`, `MenuIconBox`, serta aksi sekunder pada `ErrorStateView`), dan pembaruan `DashboardScreen.kt` dengan *hero card* bergradasi serta kartu menu berikon warna.
- **Integrasi Navigasi CRUDS 4–5 & Perbaikan Inisialisasi** (`1cb97fc`): Penambahan inisialisasi `ApiClient.init(applicationContext)` pada `MainActivity.kt` untuk mengatasi `IllegalStateException` saat login, penautan seluruh rute CRUDS 4–5 beserta *role guard* pada `AppNavigation.kt`, serta perbaikan lint `stringResource` untuk pesan sesi berakhir global.

### 📅 Pertemuan 15 (Minggu 6 — 30 Desember 2026)
- **Pembersihan Duplikat & Pesan Validasi Resource** (`56ee54c`): Penghapusan 7 duplikat resource (`err_genre_desc_too_long`, `err_game_title_invalid`, `err_game_platform_invalid`, `err_game_developer_invalid`, `err_game_synopsis_too_long`, `err_journal_title_invalid`, `err_journal_review_invalid`) serta pembaruan pesan error validasi ketat di `res/values/strings.xml` (232 string unik).
- **Pengetatan Validator Terpusat** (`0a32217`): Penguatan `InputValidator` (di dalam `JournalValidator.kt`), `JournalValidator`, dan `LocalFileValidator.kt` — mencakup larangan angka pada nama lengkap dan nama genre, *allowlist* tanda baca umum pada judul game/platform/developer/jurnal, pemblokiran karakter kontrol dan simbol ``< > { } \ ` ^ ~``, batas panjang kolom sesuai Kamus Data dan maks. 72 karakter sandi `bcrypt`, larangan spasi awal/akhir sandi, validasi tanggal kalender riil (`1970` s.d. hari ini) dan durasi 1 desimal (`0.0–99999.9`), helper `filter...Input(...)`, serta proteksi nama *reserved* sistem, `canonicalFile`, dan batas 500 KB UTF-8 pada berkas `.txt`.
- **Integrasi Validasi & Anti Double-Submit ViewModel** (`e07ccc2`): Penerapan validasi ketat `InputValidator` serta penjagaan `isLoading`/`isSubmitting` pada `AuthViewModel.kt`, `ProfileViewModel.kt`, `UserViewModel.kt`, dan `GenreViewModel.kt`.
- **Picker UI & Filter Input Real-Time** (`1a313fb`): Penambahan `ReleaseYearPickerField` pada `GameScreens.kt` (pemilih tahun bertombol kalender `1970` s.d. tahun berjalan + 1 tanpa bulan/tanggal/jam), `JournalDatePickerField` (`DatePickerDialog` yang mengunci tanggal masa depan) dan `PlayDurationPickerField` (tombol `-`/`+` jam dan menit kelipatan 6 = `0.1 jam` selaras `DECIMAL(6,1)`) pada `JournalScreens.kt`, filter input karakter *real-time* di `onValueChange` (termasuk dialog ekspor `.txt`), validasi klien langsung sebelum menyimpan, serta perbaikan stabilitas state `selectedGenreId` dan `selectedGameId`.

### 📅 Pertemuan 16 (Minggu 7 — Finalisasi & Audit SRS Pra-Demo, 1 Januari 2027)
- **Perbaikan Format Resource & Penambahan String/Dimensi** (`56cf655`): Perbaikan 6 *escape sequence* ilegal `\%` pada `res/values/strings.xml`, penambahan resource label `NavigationBar`, pesan *role guard*, dan picker durasi bermain (total 252 string unik), serta penambahan `gv_picker_max_height` (`320dp`) pada `res/values/dimens.xml`.
- **Perbaikan Sesi Logout & Penanganan Error Refresh** (`3a001fd`): Pengecualian `/auth/logout` dari `TokenAuthenticator` disertai rotasi token sekali di `AuthRepository.logout()` agar sesi baru hasil refresh ikut dicabut saat JWT kedaluwarsa, pembatasan pembersihan sesi hanya pada kegagalan `400`/`401` (bukan `500` sesaat), serta pencegahan pemanggilan ganda `notifySessionExpired()`.
- **Penguatan Validasi CRUDS 5 File Lokal** (`e40bda5`): Penambahan validasi isi tidak kosong dan batas 500 KB UTF-8 sebelum penulisan disk serta pengecekan duplikat nama berkas secara *case-insensitive* pada `LocalJournalFileRepository.kt`.
- **Penyelarasan Arsitektur MVVM & Manajemen State ViewModel** (`5e41f65`): Pemusatan validasi `InputValidator.validateGame(...)` ke `GameViewModel.kt`, penambahan penjaga anti *double-submit* (`isSubmitting`), pembatalan `Job` pencarian sebelumnya, pengosongan `selected*` saat memuat detail, penanganan error `loadGamesForForm()`/`loadGenresList()`, penghapusan *silent fallback* ekspor `.txt`, serta penambahan `resetState()` pada `GenreViewModel`, `GameViewModel`, `JournalViewModel`, dan `LocalFileViewModel`.
- **NavigationBar Role-Based & Role Guard Rute** (`44a29d3`): Penambahan `NavigationBar` berbasis peran (`ADMIN` & `GAMER`) pada `DashboardScreen.kt` sesuai SRS Bab 4.1 dan Tabel 4.1, penambahan *role guard* di level rute `AppNavigation.kt`, pembersihan *back stack* (`popUpTo(0)` + `launchSingleTop`), serta pemanggilan `resetFeatureViewModels()` saat login, logout, dan sesi berakhir.
- **Pembersihan Hardcode UI & Penyelarasan Edit Jurnal** (`614b9eb`): Penghapusan teks hardcode pada `PlayDurationPickerField` (`JournalScreens.kt`) dan dimensi `320.dp` pada `ReleaseYearPickerField` (`GameScreens.kt`), penguncian dropdown `Pilih Judul Game` saat mode edit jurnal sesuai `REQ-31`, penambahan tampilan `errorMessage` pada `UserDetailScreen`, pembatasan pencarian `.take(100)`, serta penonaktifan input/tombol saat `isSubmitting`.