# Catatan Minggu 03: Inheritance

## Yang saya kerjakan
Saya melengkapi `Ruang`, `Laptop`, dan `AlatLab` sebagai turunan `Aset`. Setiap subclass menyimpan data khusus jenisnya, memanggil konstruktor induk dengan `super(kode, nama)`, dan menyediakan getter serta `getJenis()`. Validasinya: kapasitas ruang harus lebih dari 0, spesifikasi dan nomor inventaris laptop tidak boleh kosong, laboratorium tidak boleh kosong, dan tingkat risiko tidak boleh null. Setelah itu saya menjalankan `.\scripts\uji.ps1 -minggu 3` dan semua tes lulus (19 tes, 0 gagal).

## Keputusan desain
Data yang dimiliki semua aset (kode, nama, status, kondisi) tetap di `Aset`. Data khusus ada di subclass: kapasitas pada `Ruang`, spesifikasi dan nomor inventaris pada `Laptop`, serta laboratorium dan tingkat risiko pada `AlatLab`.
- Field khusus saya buat `private final` dan hanya diberi getter, karena tugas hanya meminta data disimpan dan dibaca, bukan diubah setelah objek dibuat.
- Teks diperiksa dengan `isBlank()` tanpa mengubah nilai yang disimpan, sama seperti validasi di `Aset` (tidak ada normalisasi).
- `super(kode, nama)` dipanggil lebih dulu supaya validasi `Aset` tetap berjalan, baru data khusus subclass divalidasi.
- Contoh inheritance yang kurang tepat dibanding komposisi: aturan denda keterlambatan. Jika denda diwariskan lewat subclass, aturannya terikat pada jenis aset dan sulit diganti atau dipakai bersama. Aturan denda lebih cocok menjadi objek strategi yang dimiliki aset (komposisi), sehingga laptop dan alat lab bisa memakai aturan yang sama tanpa harus punya hubungan induk-anak hanya karena aturan itu.


## Kendala
Saya perlu memastikan validasi `Aset` tetap berjalan saat objek subclass dibuat, sehingga setiap konstruktor subclass memanggil `super` terlebih dahulu. Pada `AlatLab`, laboratorium diperiksa sebagai teks, sedangkan tingkat risiko diperiksa terhadap null karena tipenya enum. Karena `Aset` bersifat abstrak dan mewajibkan `hitungDenda()`, setiap subclass juga harus meng-override-nya agar bisa dikompilasi.

## Penggunaan AI
- Alat yang dipakai: 
- Bagian yang dibantu AI: pengisian field, konstruktor, getter, validasi, dan override `getJenis()` pada `Ruang`, `Laptop`, dan `AlatLab`; serta penyusunan draf catatan minggu 3.
- Prompt utama:
  1. panduan alur untuk mengerjakan mimggu 03
  2. "Rapikan seluruh kode dan catatan minggu 3 supaya gayanya sama dengan minggu 2 yang sudah saya kerjakan."
  3. "Apakah kode Ruang, Laptop, dan AlatLab saya sudah sesuai aturan tugas minggu 3? Jelaskan alasannya,"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya tidak mengubah isi kode hasil AI setelah memeriksanya dan menjalankan `uji.ps1 -minggu 3` sampai hijau. Saya sempat diberi saran menghapus override `hitungDenda` karena itu materi Minggu 4, tetapi saya tidak memakainya karena `Aset` sudah abstrak sehingga setiap subclass wajib meng-override-nya.
- Satu hal yang saya pahami lebih baik sekarang:  subclass dapat memakai data dan validasi induk lewat `super`, sementara data khas tetap di subclass. Inheritance cocok untuk hubungan "adalah", sedangkan komposisi lebih cocok untuk aturan yang bisa diganti atau dipakai bersama.

