# NotanView — Pencari Nilai Plein-Air & HUD Komposisi

**NotanView** (`com.northfield.notanview`) adalah viewfinder lukisan dan sketsa plein-air khusus yang dibangun dengan Kotlin asli dan Jetpack Compose.

## Fitur Utama
- **Viewfinder Tonal Langsung:** Notan 2-langkah waktu nyata (dial busur ambang batas hitam/putih yang dapat disesuaikan), peta nilai Munsell 3/5/9-langkah, dan filter isolator optik Merah/Hijau.
- **Retikel Komposisi Interaktif:** Aturan Sepertiga, Spiral Emas yang dapat diputar & dicerminkan, Diagonal Barok & Sinister, dan masker pangkas `1:1.414` / `4:5` / `16:9` / `1:1`.
- **Superpower Lapangan Ramah Sarung Tangan:** Shutter Tombol Volume Perangkat Keras, Ubin Pengaturan Cepat, Pintasan Peluncur, dan Widget Beranda Jetpack Glance.
- **Kartu Palet Pigmen:** Catat rasio campuran tabung cat air, gouache, atau minyak dan catatan kertas secara offline di samping setiap titik.
- **Offline-First & Pro Komersial:** Inti gratis offline 100% dengan nol iklan dan nol login paksa. Pro opsional membuka kritik massa nilai Gemini 2.5 Flash, lembar studi lapangan PDF yang dapat dicetak, prasetel langkah nilai 2 hingga 12 kustom, dan sinkronisasi buku sketsa cloud Google opsional.

## Membangun
```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```