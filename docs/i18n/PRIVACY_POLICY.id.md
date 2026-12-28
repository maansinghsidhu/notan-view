# Kebijakan Privasi NotanView

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Alamat:** 89 Queens Head Road, Birmingham, UK

## 1. Offline-First & Minimal Permissions
NotanView dirancang untuk bekerja 100% secara offline dengan nol iklan dan nol pelacak iklan pihak ketiga.
- **Kamera (`android.permission.CAMERA`):** Digunakan secara ketat pada perangkat untuk merender peta nilai luminans waktu nyata dan mengambil studi lapangan lokal. Bingkai kamera mentah tidak pernah diunggah tanpa tindakan eksplisit Anda.
- **Penyimpanan Lokal:** Studi yang diambil, kartu palet pigmen, dan preferensi disimpan secara lokal di perangkat Anda menggunakan Room dan DataStore.

## 2. Sinkronisasi Cloud Opsional & Kritik AI (Pro)
- **Masuk Google Opsional:** Masuk tidak pernah diwajibkan. Jika Anda memilih untuk mengaktifkan Sinkronisasi Buku Sketsa Cloud di Pengaturan, Firebase Authentication (`notan-view-35949`) dan Cloud Firestore (`notan-view`) hanya menyimpan metadata studi dan catatan pigmen Anda sendiri di bawah dokumen pengguna pribadi Anda.
- **Kritik Nilai AI (Gemini 2.5 Flash melalui Firebase AI Logic):** Saat Anda secara eksplisit mengetuk *Analisis Massa Nilai (AI)*, hanya thumbnail studi yang dipilih dan metrik distribusi nilai yang dikirimkan untuk pembuatan kritik.
- **Penagihan Play:** Pembelian dalam aplikasi dan langganan diproses secara eksklusif oleh Google Play Billing.

## 3. Penghapusan Data & Kontak
Anda dapat menghapus studi individual dan kartu pigmen secara langsung di dalam aplikasi, keluar kapan saja, atau menghubungi `support@northfieldsoftware.co.uk` untuk meminta penghapusan catatan cloud.