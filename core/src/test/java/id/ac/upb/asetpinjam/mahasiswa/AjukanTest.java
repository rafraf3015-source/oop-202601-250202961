package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

/** Tes saya untuk JadwalPeminjaman.ajukan, termasuk keputusan status yang menempati jadwal dan kuota. */
class AjukanTest {

    private static final Peminjam BUDI = new Peminjam("U1", "Budi");
    private static final Peminjam SITI = new Peminjam("U2", "Siti");
    private static final Aset RUANG_A = new Ruang("R1", "Ruang A", 30);
    private static final Aset RUANG_B = new Ruang("R2", "Ruang B", 30);
    private static final Aset LAPTOP_1 = new Laptop("L1", "Laptop 1", "i5 16GB", "INV-1");
    private static final Aset LAPTOP_2 = new Laptop("L2", "Laptop 2", "i7 32GB", "INV-2");

    private static LocalDateTime jam(int jam) {
        return LocalDateTime.of(2026, 11, 20, jam, 0);
    }

    private static Peminjaman pinjam(String id, Peminjam peminjam, Aset aset, int mulai, int selesai,
            StatusPeminjaman status) {
        Peminjaman p = new Peminjaman(id, peminjam, aset, jam(mulai), jam(selesai));
        p.setStatusDariPenyimpanan(status);
        return p;
    }

    private static Peminjaman pinjam(String id, Peminjam peminjam, Aset aset, int mulai, int selesai) {
        return pinjam(id, peminjam, aset, mulai, selesai, StatusPeminjaman.DIAJUKAN);
    }

    @Test
    void ajukanTanpaMasalahMenambahkanKeJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("A", BUDI, RUANG_A, 9, 11)));

        assertEquals(1, jadwal.semuaUrutMulai().size());
    }

    @Test
    void ajukanBentrokMelemparExceptionDenganKodeAsetDanJadwalTidakBerubah() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.ajukan(pinjam("A", BUDI, RUANG_A, 9, 11));

        PeminjamanBentrokException e = assertThrows(PeminjamanBentrokException.class,
                () -> jadwal.ajukan(pinjam("B", SITI, RUANG_A, 10, 12)));

        assertTrue(e.getMessage().contains("R1"));
        assertFalse(e.getMessage().contains("TODO"));
        assertEquals(1, jadwal.semuaUrutMulai().size());
    }

    @Test
    void ajukanDiBatasWaktuTidakBentrok() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.ajukan(pinjam("A", BUDI, RUANG_A, 9, 11));

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", SITI, RUANG_A, 11, 13)));

        assertEquals(2, jadwal.semuaUrutMulai().size());
    }

    @Test
    void laptopMelebihiKuotaMelemparExceptionDenganIdPeminjamDanKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, LAPTOP_1, 8, 9, StatusPeminjaman.DISETUJUI));

        KuotaHabisException e = assertThrows(KuotaHabisException.class,
                () -> jadwal.ajukan(pinjam("B", BUDI, LAPTOP_2, 10, 11)));

        assertTrue(e.getMessage().contains("U1"));
        assertTrue(e.getMessage().contains("1"));
        assertFalse(e.getMessage().contains("TODO"));
        assertEquals(1, jadwal.semuaUrutMulai().size());
    }

    @Test
    void laptopDipinjamDihitungDalamKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, LAPTOP_1, 8, 9, StatusPeminjaman.DIPINJAM));

        assertThrows(KuotaHabisException.class, () -> jadwal.ajukan(pinjam("B", BUDI, LAPTOP_2, 10, 11)));
    }

    @Test
    void kuotaHanyaBerlakuUntukLaptop() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, LAPTOP_1, 8, 9, StatusPeminjaman.DISETUJUI));

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", BUDI, RUANG_B, 10, 11)));
    }

    @Test
    void kuotaDihitungPerPeminjam() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, LAPTOP_1, 8, 9, StatusPeminjaman.DISETUJUI));

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", SITI, LAPTOP_2, 10, 11)));
    }

    @Test
    void statusDiajukanTidakDihitungDalamKuota() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, LAPTOP_1, 8, 9, StatusPeminjaman.DIAJUKAN));

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", BUDI, LAPTOP_2, 10, 11)));
    }

    @Test
    void peminjamanDitolakTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, RUANG_A, 9, 11, StatusPeminjaman.DITOLAK));

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", SITI, RUANG_A, 9, 11)));
    }

    @Test
    void peminjamanDibatalkanTidakMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, RUANG_A, 9, 11, StatusPeminjaman.DIBATALKAN));

        assertDoesNotThrow(() -> jadwal.ajukan(pinjam("B", SITI, RUANG_A, 9, 11)));
    }

    @Test
    void peminjamanDisetujuiMasihMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);
        jadwal.tambah(pinjam("A", BUDI, RUANG_A, 9, 11, StatusPeminjaman.DISETUJUI));

        assertThrows(PeminjamanBentrokException.class, () -> jadwal.ajukan(pinjam("B", SITI, RUANG_A, 10, 12)));
    }
}
