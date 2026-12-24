package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.JenisAset;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Badan permintaan untuk membuat aset. Atribut yang dipakai bergantung pada jenis:
 * RUANG: kapasitas; LAPTOP: spesifikasi, nomorInventaris; ALAT_LAB: laboratorium, tingkatRisiko.
 *
 * <p>Hanya {@code jenis}, {@code kode}, dan {@code nama} wajib untuk semua jenis, jadi hanya ketiganya yang
 * diberi anotasi validasi. Atribut khusus jenis sengaja tidak diberi {@code @NotNull}: kapasitas tidak wajib saat
 * membuat LAPTOP, dan sebaliknya. Pemeriksaan per jenis dilakukan oleh {@code AsetFactory.buat(...)}, dan
 * pelanggarannya menjadi HTTP 400 lewat GlobalExceptionHandler.
 */
public record AsetRequest(
        @NotNull(message = "Jenis aset wajib diisi") JenisAset jenis,
        @NotBlank(message = "Kode aset wajib diisi") String kode,
        @NotBlank(message = "Nama aset wajib diisi") String nama,
        Integer kapasitas,
        String spesifikasi,
        String nomorInventaris,
        String laboratorium,
        String tingkatRisiko) {
}