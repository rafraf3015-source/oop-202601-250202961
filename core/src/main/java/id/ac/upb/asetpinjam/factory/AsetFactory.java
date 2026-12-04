package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Membuat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     *
     * @throws IllegalArgumentException jika jenis null, jumlah atribut salah, angka tidak valid,
     *     atau nama tingkat risiko tidak dikenal
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }
        if (atribut == null) {
            throw new IllegalArgumentException("Atribut tidak boleh null");
        }
        switch (jenis) {
            case RUANG:
                periksaJumlah(jenis, atribut, 1);
                return new Ruang(kode, nama, ubahKeAngka(atribut[0], "Kapasitas"));
            case LAPTOP:
                periksaJumlah(jenis, atribut, 2);
                return new Laptop(kode, nama, atribut[0], atribut[1]);
            case ALAT_LAB:
                periksaJumlah(jenis, atribut, 2);
                return new AlatLab(kode, nama, atribut[0], ubahKeTingkatRisiko(atribut[1]));
            default:
                throw new IllegalArgumentException("Jenis aset tidak dikenal: " + jenis);
        }
    }

    private static void periksaJumlah(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException("Jenis " + jenis + " butuh " + diharapkan
                    + " atribut, tetapi diberi " + atribut.length);
        }
    }

    private static int ubahKeAngka(String teks, String namaField) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(namaField + " harus berupa angka: " + teks, e);
        }
    }

    private static TingkatRisiko ubahKeTingkatRisiko(String teks) {
        if (teks == null) {
            throw new IllegalArgumentException("Tingkat risiko tidak boleh null");
        }
        try {
            return TingkatRisiko.valueOf(teks.trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Tingkat risiko tidak dikenal: " + teks, e);
        }
    }
}