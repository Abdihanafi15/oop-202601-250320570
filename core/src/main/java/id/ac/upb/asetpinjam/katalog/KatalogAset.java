package id.ac.upb.asetpinjam.katalog;

import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Katalog aset di memori. tambah() dan semua() DISEDIAKAN; Anda mengerjakan dua overload cari() (minggu 4). */
public class KatalogAset {

    private final List<Aset> daftar = new ArrayList<>();

    public void tambah(Aset aset) {
        daftar.add(aset);
    }

    public List<Aset> semua() {
        return List.copyOf(daftar);
    }

    /** Mencari aset yang namanya memuat kata kunci tanpa membedakan huruf besar/kecil. */
    public List<Aset> cari(String kata) {
        if (kata == null) {
            return List.of();
        }
        String kunci = kata.toLowerCase(Locale.ROOT);
        List<Aset> hasil = new ArrayList<>();
        for (Aset aset : daftar) {
            if (aset.getNama().toLowerCase(Locale.ROOT).contains(kunci)) {
                hasil.add(aset);
            }
        }
        return hasil;
    }

    /** Mencari aset yang namanya memuat kata kunci dan memiliki jenis sesuai filter. */
    public List<Aset> cari(String kata, JenisAset jenis) {
        if (jenis == null) {
            return List.of();
        }
        List<Aset> hasil = new ArrayList<>();
        for (Aset aset : cari(kata)) {
            if (aset.getJenis() == jenis) {
                hasil.add(aset);
            }
        }
        return hasil;
    }
}
