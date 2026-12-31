# MonopolyKu Indonesia

Proyek Android Kotlin + Jetpack Compose untuk game papan lokal 4 pemain.

## Membuka proyek
1. Ekstrak ZIP.
2. Buka Android Studio.
3. Pilih **Open** lalu pilih folder `MonopolyKuIndonesia`.
4. Tunggu Gradle Sync selesai.
5. Hubungkan HP Android dengan USB debugging atau gunakan emulator.
6. Tekan **Run**.

## Konfigurasi
- Application ID: `id.monopolyku.indonesia`
- Minimum Android: Android 6.0 (API 23)
- Compile/Target SDK: 35
- Bahasa: Kotlin
- UI: Jetpack Compose
- Mode: Offline, 4 pemain di satu perangkat

## Catatan versi 1.0
Ini adalah fondasi game lokal yang bisa dimainkan dan dikembangkan. Mekanik dasar meliputi giliran, dadu, properti, sewa, pajak, kartu acak, penjara, pembangunan, kebangkrutan, dan mulai ulang.

Belum termasuk penyimpanan sesi setelah aplikasi ditutup, perdagangan antar pemain, hipotek, lelang, aturan set lengkap warna properti, dan multiplayer jaringan. Papan 40 petak ditampilkan dalam kisi ringkas agar mudah diuji pada berbagai ukuran layar.


## Build APK melalui GitHub dari HP
1. Buat repository GitHub baru, misalnya `MonopolyKuIndonesia`.
2. Upload seluruh isi folder proyek ke branch `main`, termasuk folder tersembunyi `.github/workflows`.
3. Buka tab **Actions** pada repository dan pilih workflow **Build MonopolyKu Indonesia APK**.
4. Jika workflow belum berjalan otomatis, tekan **Run workflow**.
5. Tunggu job selesai, buka hasil run, lalu unduh artifact `MonopolyKu-Indonesia-debug`.
6. Ekstrak ZIP artifact untuk memperoleh `app-debug.apk`.

Workflow menggunakan Java 17, Android SDK 35, dan Gradle 8.9. APK debug ditujukan untuk pengujian; distribusi publik sebaiknya memakai build release yang ditandatangani.
