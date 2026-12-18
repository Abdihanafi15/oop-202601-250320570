# Asumsi dan Keputusan Desain

Dokumen ini mencatat keputusan desain untuk aturan yang belum ditentukan secara kaku di `docs/aturan-bisnis.md` serta asumsi implementasi tambahan.

## Aturan ambigu dari docs/aturan-bisnis.md

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: tidak bentrok; interval peminjaman diperlakukan sebagai setengah terbuka `[mulai, selesai)`.
- Alasan: pergantian peminjam dapat dilakukan tepat pada jam selesai tanpa kedua peminjaman memakai aset bersamaan.
- Dampak ke kode: `JadwalPeminjaman.bentrok` menggunakan perbandingan ketat `baru.getMulai().isBefore(ada.getSelesai()) && ada.getMulai().isBefore(baru.getSelesai())`.
- Tes yang membuktikan: `mahasiswa.BatasBentrokTest.selesaiSamaDenganMulai`, `mahasiswa.AturanDanKeputusanTest.mulaiSamaDenganSelesaiSebelumnyaTidakBentrok`.

## A-02: pembulatan keterlambatan kurang dari satu hari penuh
- Pertanyaan: Bagaimana denda dihitung bila terlambat 1 menit atau 25 jam? (Sistem hanya mengenal hari bulat pada `hitungDenda`.)
- Keputusan: keterlambatan dibulatkan ke atas per hari penuh (*ceiling*), sehingga terlambat 1 menit dihitung 1 hari dan 25 jam dihitung 2 hari.
- Alasan: memberikan kepastian hukum dan mendorong pengembalian tepat waktu sebelum batas jam berakhir.
- Dampak ke kode: lapisan pemanggil `hitungDenda(int hariTerlambat)` (pada layanan/API) mengonversi selisih waktu ke `hariTerlambat` dengan pembulatan ke atas sebelum memanggil `AturanDenda.hitung(aset, hariTerlambat)`.
- Tes yang membuktikan: `Minggu04PolimorfismeTest.nolHariBerartiNolDenda`, `mahasiswa.AturanDanKeputusanTest.dendaProgresifBertingkatSesuaiRumusAsumsi`.

## A-03: peminjam sama meminjam aset sama dua kali pada hari yang sama
- Pertanyaan: Bolehkah satu peminjam meminjam aset yang sama dua kali pada hari yang sama?
- Keputusan: boleh, selama rentang waktunya tidak bentrok dan (untuk laptop) kuota aktifnya masih mencukupi.
- Alasan: seorang dosen atau mahasiswa bisa saja meminjam ruang atau alat untuk sesi pagi dan sesi sore secara terpisah tanpa memblokir peminjam lain di jam istirahat.
- Dampak ke kode: `JadwalPeminjaman.bentrok` dan `JadwalPeminjaman.ajukan` hanya memeriksa tumpang tindih waktu dan kuota laptop aktif, tidak melarang peminjam yang sama pada hari yang sama.
- Tes yang membuktikan: `mahasiswa.AturanDanKeputusanTest.peminjamSamaBolehMeminjamAsetSamaDuaKaliDiHariSamaJikaTidakBentrok`.

## A-04: tanggungan biaya jika kondisi aset lebih buruk tanpa saksi
- Pertanyaan: Siapa menanggung biaya bila kondisi aset saat kembali lebih buruk dan tidak ada saksi?
- Keputusan: peminjam terakhir yang memegang aset bertanggung jawab selama petugas tidak mencatat kondisi awal yang sudah rusak saat serah terima.
- Alasan: peminjaman resmi mensyaratkan pemeriksaan serah terima oleh petugas; tanpa catatan kerusakan awal, aset diasumsikan layak saat diserahkan.
- Dampak ke kode: alur pengembalian mencatat perubahan `Kondisi` pada `Aset` melalui `setKondisi`.
- Tes yang membuktikan: `mahasiswa.AturanDanKeputusanTest.asetRusakTidakBisaDipinjamMeskipunKondisiBaik`.

## A-05: pengajuan disetujui namun aset rusak sebelum serah terima
- Pertanyaan: Apa yang terjadi pada pengajuan yang sudah disetujui bila aset dinyatakan rusak sebelum serah terima?
- Keputusan: petugas atau sistem membatalkan pengajuan tersebut (`DISETUJUI -> DIBATALKAN`) dan status aset diubah menjadi `RUSAK`.
- Alasan: aset yang rusak tidak layak diserahkan, dan status `DIBATALKAN` membebaskan kembali jadwal serta kuota peminjam.
- Dampak ke kode: `Peminjaman.ubahStatus(StatusPeminjaman.DIBATALKAN)` diizinkan dari `DISETUJUI`, dan `Aset.bisaDipinjam()` mengembalikan `false` bila status `RUSAK`.
- Tes yang membuktikan: `mahasiswa.AturanDanKeputusanTest.statusDibatalkanTidakMenempatiJadwal`, `mahasiswa.AturanDanKeputusanTest.asetRusakTidakBisaDipinjamMeskipunKondisiBaik`.


## A-06: pembatalan mendadak dan pembatalan dari status DIAJUKAN
- Pertanyaan: Apakah pembatalan mendadak (kurang dari 1 jam sebelum mulai) dikenai sanksi? Bolehkah DIAJUKAN langsung DIBATALKAN?
- Keputusan: pembatalan mendadak tidak dikenai denda uang, dan mengikuti aturan pasti transisi status di `docs/aturan-bisnis.md`, `DIAJUKAN` tidak langsung ke `DIBATALKAN` melainkan ditolak (`DITOLAK`) oleh petugas atau disetujui dulu baru `DIBATALKAN`.
- Alasan: menjaga konsistensi mesin status (*state machine*) sesuai aturan pasti di `docs/aturan-bisnis.md`.
- Dampak ke kode: `Peminjaman.ubahStatus` hanya mengizinkan `DIAJUKAN -> DISETUJUI, DITOLAK` dan `DISETUJUI -> DIPINJAM, DIBATALKAN`.
- Tes yang membuktikan: `Minggu09ExceptionTest.perpindahanTidakSahMelemparStatusTidakSahException`.

## A-07: status DITOLAK/DIBATALKAN di jadwal dan status DIAJUKAN dalam kuota
- Pertanyaan: Apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal? Apakah DIAJUKAN dihitung dalam kuota?
- Keputusan: `DITOLAK` dan `DIBATALKAN` tidak menempati jadwal lagi; `DIAJUKAN` tidak dihitung dalam kuota laptop (hanya `DISETUJUI` dan `DIPINJAM` yang dihitung).
- Alasan: slot waktu yang pengajuannya ditolak atau dibatalkan harus dapat dipakai peminjam lain, sedangkan pengajuan yang belum disetujui belum mengikat aset fisik.
- Dampak ke kode: `JadwalPeminjaman.bentrok` mengecualikan status `DITOLAK` dan `DIBATALKAN`; `JadwalPeminjaman.ajukan` hanya menghitung status `DISETUJUI` dan `DIPINJAM` untuk kuota laptop.
- Tes yang membuktikan: `mahasiswa.AturanDanKeputusanTest.statusDiajukanTidakMenghabiskanKuotaLaptop`, `mahasiswa.AturanDanKeputusanTest.statusDitolakTidakMenempatiJadwal`, `mahasiswa.AturanDanKeputusanTest.statusDibatalkanTidakMenempatiJadwal`.

## Asumsi lain

## A-08: rumus denda progresif bertingkat
- Pertanyaan: Bagaimana rumus perhitungan `DendaProgresif`?
- Keputusan: tarif harian bertingkat berdasarkan lama keterlambatan menggunakan `dendaHarian = aset.hitungDenda(1)`:
  - Hari ke-1 s.d. ke-3: `1x` `dendaHarian` per hari.
  - Hari ke-4 s.d. ke-7: `1,5x` `dendaHarian` per hari (`dendaHarian * 3 / 2`).
  - Hari ke-8 ke atas: `2x` `dendaHarian` per hari.
- Alasan: memberi toleransi wajar untuk keterlambatan 1-3 hari (sama dengan `DendaFlat`), lalu meningkatkan efek jera secara bertahap tanpa melonjak secara eksponensial. Rumus ini juga menjamin nilai tidak pernah lebih murah dari `DendaFlat`, monoton naik, dan lebih mahal pada hari ke-30.
- Dampak ke kode: `DendaProgresif.hitung(Aset, int)`.
- Tes yang membuktikan: `Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal`, `mahasiswa.AturanDanKeputusanTest.dendaProgresifBertingkatSesuaiRumusAsumsi`.
