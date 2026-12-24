package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.api.umum.Halaman;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Logika aplikasi di antara controller dan repository.
 * Objek aset selalu dibuat lewat AsetFactory dari modul core, bukan per jenis di sini.
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Membuat aset dari permintaan lalu menyimpannya.
     *
     * <p>Objek dibuat dulu supaya data yang tidak valid ditolak sebelum pemeriksaan kode ganda,
     * dan kode yang dicek adalah kode yang benar-benar tersimpan.
     *
     * @throws IllegalArgumentException jika data tidak valid untuk jenisnya
     * @throws AsetSudahAdaException jika kode sudah dipakai
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("Jenis aset wajib diisi");
        }
        Aset aset = AsetFactory.buat(permintaan.jenis(), permintaan.kode(), permintaan.nama(),
                atributUntuk(permintaan));
        if (repository.cariByKode(aset.getKode()).isPresent()) {
            throw new AsetSudahAdaException(aset.getKode());
        }
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** @throws AsetTidakDitemukanException jika kode tidak ada */
    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
        return AsetResponse.dari(aset);
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream()
                .map(AsetResponse::dari)
                .toList();
    }

    /** Daftar aset per halaman (nomor halaman mulai dari 0), memakai pembungkus generik Halaman. */
    public Halaman<AsetResponse> halaman(int halaman, int ukuran) {
        return Halaman.dari(semua(), halaman, ukuran);
    }

    /** @throws AsetTidakDitemukanException jika kode tidak ada */
    public void hapus(String kode) {
        if (!repository.hapus(kode)) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    /**
     * Memilih atribut sesuai jenis, dengan urutan yang diminta AsetFactory.
     * Nilai kosong (null) diteruskan apa adanya, dan AsetFactory yang menolaknya dengan
     * IllegalArgumentException. Dengan begitu aturan per jenis hanya ada di satu tempat.
     */
    private static String[] atributUntuk(AsetRequest p) {
        return switch (p.jenis()) {
            case RUANG -> new String[] {p.kapasitas() == null ? null : String.valueOf(p.kapasitas())};
            case LAPTOP -> new String[] {p.spesifikasi(), p.nomorInventaris()};
            case ALAT_LAB -> new String[] {p.laboratorium(), p.tingkatRisiko()};
        };
    }
}