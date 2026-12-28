# Kebijakan Privasi — BeadCheck

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak:** maanindersinghsidhu@gmail.com

## 1. Arsitektur Offline-Pertama

Kalkulator parameter pengelasan inti BeadCheck, visualizer penampang profil manik interaktif, panduan cacat, dan penyimpanan resep lokal beroperasi 100% offline di perangkat Anda tanpa memerlukan akun atau koneksi internet.

## 2. Akses Kamera &amp; Foto

- `android.permission.CAMERA` dan pemilihan foto galeri digunakan semata-mata ketika Anda memilih untuk mengambil atau memilih foto manik las untuk Kritikus AI Manik Pro.
- Saat menggunakan kritik Gemini 2.5 Flash langsung (Pro), foto las yang dipilih dan parameter pengelasan aktif dikirim dengan aman ke Firebase AI Logic semata-mata untuk menghasilkan hasil diagnostik Anda dan tidak dijual atau digunakan untuk iklan.

## 3. Akun Opsional &amp; Sinkronisasi Cloud

- Masuk dengan Google (melalui Android Credential Manager dan Firebase Authentication) bersifat opsional.
- Jika Anda masuk dan mengaktifkan Sinkronisasi Armada, profil mesin welder, resep las, dan audit manik Anda disimpan di jalur pengguna terisolasi Anda di dalam Cloud Firestore (`fleet-04-maani` / `bead-check`) semata-mata untuk cadangan multi-perangkat.

## 4. Langganan &amp; Pembayaran

Pembelian dalam aplikasi (`beadcheck_pro_monthly`, `beadcheck_pro_yearly`, `beadcheck_pro_lifetime`) diproses oleh Google Play Billing. Northfield Software LTD tidak mengumpulkan atau menyimpan nomor kartu pembayaran.

## 5. Penghapusan Data &amp; Permintaan

Anda dapat keluar atau menghapus resep dan mesin yang disimpan di dalam aplikasi kapan saja, atau mengirim email ke `maanindersinghsidhu@gmail.com` untuk meminta penghapusan catatan yang disinkronkan cloud.
