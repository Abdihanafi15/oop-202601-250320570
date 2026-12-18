# Catatan Minggu 05: Abstraction

## Yang saya kerjakan
Minggu ini saya mengisi `bisaDipinjam()` di `Aset`. Hasilnya true hanya kalau status aset TERSEDIA dan kondisinya bukan RUSAK_BERAT. Setelah itu `Aset` saya ubah jadi `abstract`, begitu juga `getJenis()` dan `hitungDenda(int)`. Lalu saya membuat dua aturan denda: `DendaFlat` yang memanggil `aset.hitungDenda(hari)`, dan `DendaProgresif` yang dendanya makin berat kalau telat makin lama. Rumus progresifnya saya catat di `docs/asumsi.md`. Terakhir saya menjalankan `.\scripts\uji.ps1 -minggu 5` dan semua tes lulus ([isi jumlah tes] tes, 0 gagal).

## Keputusan desain
- **Rumus `DendaProgresif`.** Denda dihitung bertingkat. Hari 1-3 memakai tarif harian biasa (1x), hari 4-7 memakai 1,5x, dan hari ke-8 ke atas memakai 2x. Tiap tingkat hanya berlaku untuk hari di rentangnya, jadi denda hari-hari awal tidak ikut naik. Saya memilih rumus ini karena mudah dijelaskan ke peminjam dan kenaikannya bertahap. Dengan rumus ini denda tidak pernah lebih murah dari flat, tidak pernah turun saat hari bertambah, dan di hari ke-30 lebih mahal dari flat.
- **Abstract class atau interface.** `Aset` saya jadikan abstract class karena semua jenis aset berbagi data dan validasi yang sama (kode, nama, status, kondisi). `AturanDenda` dan `DapatDipinjam` saya biarkan berupa interface karena isinya hanya kontrak perilaku.
- **Aset rusak.** Aturan di asumsi A-05 (aset rusak tidak boleh dipinjam) sudah terpenuhi oleh `bisaDipinjam()`, karena aset hanya bisa dipinjam kalau statusnya TERSEDIA. Bagian pembatalan pengajuannya baru saya kerjakan di `Peminjaman` pada minggu 9.

## Kendala
Setelah `Aset` jadi abstract, saya khawatir masih ada kode yang memakai `new Aset(...)`. Ternyata tes minggu 2 tetap jalan karena `TestSupport.aset(...)` otomatis memakai `Ruang`. Di `DendaProgresif`, hari negatif saya teruskan ke `aset.hitungDenda(...)` yang sudah punya validasi, jadi perilakunya sama dengan `DendaFlat`. Untuk tarif 1,5x saya memakai `dendaHarian * 3 / 2` supaya hasilnya tetap bilangan bulat (`long`).

## Penggunaan AI
- Alat yang dipakai: antigrafvity dan claude Ai
- Bagian yang dibantu AI: mengubah `Aset` jadi abstract, mengisi `bisaDipinjam()`, `DendaFlat`, `DendaProgresif`, serta draf catatan ini.
- Prompt utama:
  1. apa alur pengerjaan minggu05 dan bagaimna mengerjaknnya?
  2. Apa perbedaan abstract class dengan interface, dan kapan sebaiknya memakai masing-masing di kasus Aset dan AturanDenda?"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI sempat menyatakan klaim di asumsi A-05 ("`Aset.bisaDipinjam()` mengembalikan false bila status RUSAK") salah. Saya tidak langsung menerimanya, lalu saya cek ke kodenya: `bisaDipinjam()` mensyaratkan status TERSEDIA, jadi status selain TERSEDIA, termasuk RUSAK, otomatis tidak bisa dipinjam. Ternyata klaim saya benar, dan AI mengoreksi ucapannya. Saya juga mempertahankan rumus `DendaProgresif` bertingkat (1x, 1,5x, 2x) dan tidak memakai rumus eksponensial, karena lebih mudah dijelaskan dan angkanya tidak melonjak.
- Satu hal yang saya pahami lebih baik sekarang: abstract class cocok untuk induk yang berbagi data dan sebagian kode (`Aset`), sedangkan interface cocok untuk kontrak perilaku yang bisa dipasang ke class mana pun (`AturanDenda`, `DapatDipinjam`).