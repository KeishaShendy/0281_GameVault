# GameVault — Aplikasi Jurnal dan Manajemen Koleksi Game

Aplikasi mobile Android berbasis murni **Jetpack Compose** dan arsitektur **MVVM** yang terhubung ke REST API **MySQL (XAMPP)** untuk mencatat koleksi dan jurnal bermain video game.

## Informasi Repositori
- **Mobile Repository:** `0281_GameVault`
- **API Repository:** `0281_API_GameVault`
- **Tech Stack:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel, Retrofit, OkHttp, Preferences DataStore, Android Keystore

---

## Status Fitur (Feature Checklist)
- [x] Fitur 1 — Autentikasi & Otorisasi Opaque Token (`Login`, `Register`, `Refresh Token Rotation`, `Logout`, *Role-Based UI*)
- [ ] Fitur 2 — CRUDS 1: Manajemen Pengguna & Profil (`users`)
- [ ] Fitur 3 — CRUDS 2: Manajemen Data Master Genre (`genres`)
- [ ] Fitur 4 — CRUDS 3: Manajemen Katalog Judul Game (`games`)
- [ ] Fitur 5 — CRUDS 4: Manajemen Jurnal & Review Bermain (`journals`)
- [ ] Fitur 6 — CRUDS 5: Manajemen File Rekap Jurnal Lokal `.txt` (*Simpan & Baca File Lokal*)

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