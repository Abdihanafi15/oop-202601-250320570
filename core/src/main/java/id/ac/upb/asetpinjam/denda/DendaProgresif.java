package id.ac.upb.asetpinjam.denda;

import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;

/**
 * Minggu 5: denda yang makin berat bila makin lama terlambat.
 *
 * <p>Rumus bertingkat (tiap tingkat hanya berlaku untuk hari di rentangnya):
 * hari 1-3 tarif 1x, hari 4-7 tarif 1,5x, hari 8 ke atas tarif 2x dari tarif harian aset.
 * Rumus ini dicatat di docs/asumsi.md (A-05).
 */
public class DendaProgresif implements AturanDenda {

    @Override
    public long hitung(Aset aset, int hariTerlambat) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        // 0 hari menghasilkan 0, hari negatif ditolak oleh aset.hitungDenda
        if (hariTerlambat <= 0) {
            return aset.hitungDenda(hariTerlambat);
        }
        long dendaHarian = aset.hitungDenda(1);

        // Tingkat 1: hari 1-3, tarif 1x
        if (hariTerlambat <= 3) {
            return hariTerlambat * dendaHarian;
        }
        long dendaTingkat1 = 3 * dendaHarian;

        // Tingkat 2: hari 4-7, tarif 1,5x
        if (hariTerlambat <= 7) {
            return dendaTingkat1 + (hariTerlambat - 3) * (dendaHarian * 3 / 2);
        }
        long dendaTingkat2 = 4 * (dendaHarian * 3 / 2);

        // Tingkat 3: hari 8 ke atas, tarif 2x
        return dendaTingkat1 + dendaTingkat2 + (hariTerlambat - 7) * (dendaHarian * 2);
    }
}