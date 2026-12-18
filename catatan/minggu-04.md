# Catatan Minggu 04: Polymorphism

## Yang saya kerjakan
Saya meng-override metode `hitungDenda(int hariTerlambat)` pada `Ruang`, `Laptop`, dan `AlatLab` dengan multiplier masing-masing 1x, 2x, dan 4x dari tarif dasar `Varian.aktif().dendaPerHari`  Untuk NIM saya 250320570 (digit terakhir 0), tarif dasarnya Rp5.000 per hari, sehingga denda satu hari terlambat adalah Rp5.000 untuk Ruang, Rp10.000 untuk Laptop, dan Rp20.000 untuk AlatLab. Saya juga menambahkan metode helper `hitungDendaDasar(int hariTerlambat, int multiplier)` di `Aset` agar validasi hari negatif dan rumus perhitungannya tidak ditulis berulang di ketiga subclass. Selain itu, saya melengkapi dua metode overload `cari(String kata)` dan `cari(String kata, JenisAset jenis)` di `KatalogAset` untuk pencarian nama secara case-insensitive.
## Keputusan desain
Tidak ada keputusan bebas minggu ini karena aturannya sudah pasti. Pilihan implementasi saya: validasi `hariTerlambat < 0` dan perkalian dengan tarif varian dipusatkan di `hitungDendaDasar` agar tidak ada duplikasi, dan perkaliannya memakai `(long)` supaya tidak overflow pada jumlah hari besar. Di `KatalogAset`, `cari(kata, jenis)` memanfaatkan `cari(kata)` lalu menyaring berdasarkan jenis. Kedua metode memakai `Locale.ROOT` saat mengubah huruf menjadi kecil agar hasilnya konsisten di berbagai pengaturan sistem, dan input `null` menghasilkan daftar kosong, bukan error.

## Kendala
Saya perlu membedakan overriding dan overloading. `hitungDenda(int)` di subclass harus punya nama dan parameter yang sama persis dengan di `Aset` agar terjadi dynamic binding saat dipanggil lewat referensi bertipe `Aset`. Sebaliknya `cari(String)` dan `cari(String, JenisAset)` memakai nama sama dengan daftar parameter berbeda, itu overloading.

## Penggunaan AI
- Alat yang dipakai: Antigravity dan claude
- Bagian yang dibantu AI: implementasi `hitungDendaDasar` di `Aset`, override `hitungDenda` di `Ruang`, `Laptop`, `AlatLab`, dan dua overload `cari` di `KatalogAset`, serta penyusunan draf catatan minggu 4.
- Prompt utama:
  1. bagaimana untuk alur untuk mengerjakan minggu 04 dan bagian mana serta jelaskan perbedaan overriding dan overloading
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya memeriksa bahwa perkalian denda memakai `long` agar tidak overflow, dan bahwa input `null` pada `cari` mengembalikan daftar kosong. Hasilnya saya verifikasi dengan `uji.ps1 -minggu 4`.
- Satu hal yang saya pahami lebih baik sekarang: overriding memungkinkan objek dengan referensi induk (`Aset`) menjalankan perilaku denda yang berbeda sesuai tipe nyatanya saat runtime (dynamic binding), sedangkan overloading mempermudah pemanggil memakai nama metode yang sama dengan variasi parameter.
