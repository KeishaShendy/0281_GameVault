# GameVault — Aplikasi Jurnal dan Manajemen Koleksi Game

Aplikasi mobile Android berbasis murni **Jetpack Compose** dan arsitektur **MVVM** yang terhubung ke REST API PostgreSQL untuk mencatat koleksi dan jurnal bermain video game.

## Informasi Repositori
- **Mobile Repository:** `0281_GameVault`
- **API Repository:** `0281_API_GameVault`
- **Tech Stack:** Kotlin, Jetpack Compose (Material 3), Navigation Compose, ViewModel, Retrofit, Preferences DataStore

---

## Status Fitur (Feature Checklist)
- [ ] Fitur 1 — Autentikasi & Otorisasi JWT (`Login`, `Register`, `Refresh Token`, `Logout`, *Role-Based UI*)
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