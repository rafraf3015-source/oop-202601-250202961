package id.ac.upb.asetpinjam.api.umum;

import java.util.List;

/**
 * Minggu 13 (generics): pembungkus hasil per halaman yang dapat dipakai untuk jenis data apa pun.
 *
 * <p>Parameter tipe {@code T} membuat satu kelas ini melayani {@code Halaman<AsetResponse>} sekarang dan
 * (misalnya) {@code Halaman<PeminjamanResponse>} nanti, tanpa menyalin kode dan tanpa cast. Kompilator
 * menjaga agar semua isi halaman bertipe sama.
 *
 * @param isi data pada halaman ini
 * @param halaman nomor halaman, mulai dari 0
 * @param ukuran jumlah maksimum data per halaman
 * @param total jumlah seluruh data sebelum dipotong
 */
public record Halaman<T>(List<T> isi, int halaman, int ukuran, long total) {

    /**
     * Mengambil satu halaman dari daftar lengkap.
     *
     * @throws IllegalArgumentException jika halaman negatif atau ukuran kurang dari 1
     */
    public static <T> Halaman<T> dari(List<T> semua, int halaman, int ukuran) {
        if (halaman < 0) {
            throw new IllegalArgumentException("Nomor halaman tidak boleh negatif");
        }
        if (ukuran < 1) {
            throw new IllegalArgumentException("Ukuran halaman minimal 1");
        }
        long awal = (long) halaman * ukuran;
        List<T> potongan = semua.stream().skip(awal).limit(ukuran).toList();
        return new Halaman<>(potongan, halaman, ukuran, semua.size());
    }
}