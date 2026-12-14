# Catatan Minggu 02: Class, Object, dan Encapsulation

## Yang saya kerjakan
 - Saya membuat empat field private (`kode`, `nama`, `status`, `kondisi`), konstruktor dengan validasi, getter untuk semua field, dan setter untuk `nama`, `status`, dan `kondisi`. Status awal saya set TERSEDIA dan kondisi awal BAIK. Setelah itu saya menjalankan `.\scripts\uji.ps1 -minggu 2` dan semua tes lulus (Minggu01Test 5 tes dan Minggu02AsetTest 6 tes, 0 gagal).

## Keputusan desain
- Field `kode` saya buat `private final` dan tidak saya beri setter, karena kode adalah identitas aset yang tidak boleh berubah setelah objek dibuat. Dengan `final`, kode hanya bisa diisi sekali di konstruktor.
- Validasi saya tulis di konstruktor dan setter, dengan urutan `== null` dulu baru `isBlank()`. Urutan ini penting supaya input null memunculkan `IllegalArgumentException`, bukan `NullPointerException`. Saya memakai `isBlank()` (bukan `isEmpty()`) supaya string yang hanya berisi spasi juga ditolak.
- Validasi dilakukan sebelum field diubah, jadi kalau input salah, nilai lama tetap utuh.
- Normalisasi kode: **tidak**. Kode dan nama disimpan apa adanya, tanpa `trim()` dan tanpa diubah ke huruf besar. Alasannya, aturan tugas hanya meminta kode tidak null/kosong, dan saya tidak mau mengubah input diam-diam sehingga `getKode()` mengembalikan nilai yang berbeda dari yang dimasukkan. Konsekuensinya, `"lpt-01"` dan `"LPT-01"` dianggap kode berbeda. Asumsi ini bisa ditinjau lagi bila nanti ada aturan pencarian aset berdasarkan kode.


## Kendala
- Awalnya saya bingung kenapa pengecekan null harus ditulis lebih dulu daripada `isBlank()`. Setelah dijelaskan soal short-circuit operator `||`, saya paham bahwa kalau urutannya dibalik, `null.isBlank()` akan melempar `NullPointerException`.
- Saat menjalankan `AsetPinjamApplication`, muncul error "Port 8080 was already in use" karena proses lama masih berjalan. Saya mengatasinya dengan menghentikan proses yang memakai port itu, lalu menjalankan ulang. Error ini tidak terkait kode `Aset`.
- Panel Problems di VS Code menunjukkan 54 item. Setelah saya periksa, semuanya info berisi komentar TODO, bukan error.


## Penggunaan AI
- Alat yang dipakai: claude antrophic
- Bagian yang dibantu AI: rancangan, pengisian, dan penjelasan maksud tugas dan aturan tes, pemeriksaan kelas `Aset` (konstruktor, getter, setter), penjelasan error port 8080, dan membaca hasil `uji.ps1`. 
- Prompt utama:
  1. "jelaskan tugas minggu ke 2 dengan kode diatas bagaimna maksudnya"
  2. "apakah sudah benar untuk kodenya dan kalo di run hasilnya bagaimna, jelaskan kodenya jika benar dan berikan alasan juga kalo benar ataupun salah dari kode diatas"
  3. "coba koreksi kode yang benar dari lu dan bagian mana yang perlu gw edit"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI menyarankan mengganti komentar `TODO minggu 2` dengan Javadoc, tetapi saya tidak mengubahnya dan komentar TODO tetap saya biarkan karena tidak memengaruhi tes. Saya memilih memeriksa teks dengan `isBlank()` tetapi menyimpan nilai aslinya. Jadi spasi di awal atau akhir tidak dihapus dan huruf tidak diubah. Saya memilih ini karena tugas hanya meminta menolak nilai kosong dan tidak mewajibkan normalisasi. Saya juga membaca kembali validasi agar nama, status, atau kondisi yang tidak sah tidak mengganti nilai yang sudah tersimpan.
- Satu hal yang saya pahami lebih baik sekarang: encapsulation bukan sekadar membuat field `private`, tapi memastikan data hanya bisa berubah lewat pintu yang memvalidasi, sehingga objek `Aset` tidak pernah berada dalam keadaan tidak valid.