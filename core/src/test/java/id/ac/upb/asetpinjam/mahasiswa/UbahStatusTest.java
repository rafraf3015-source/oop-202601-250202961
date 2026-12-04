package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tes saya untuk Peminjaman.ubahStatus. Daftar perpindahan sah disalin dari docs/aturan-bisnis.md. */
class UbahStatusTest {

    private static final List<StatusPeminjaman[]> SAH = List.of(
            new StatusPeminjaman[] {StatusPeminjaman.DIAJUKAN, StatusPeminjaman.DISETUJUI},
            new StatusPeminjaman[] {StatusPeminjaman.DIAJUKAN, StatusPeminjaman.DITOLAK},
            new StatusPeminjaman[] {StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIPINJAM},
            new StatusPeminjaman[] {StatusPeminjaman.DISETUJUI, StatusPeminjaman.DIBATALKAN},
            new StatusPeminjaman[] {StatusPeminjaman.DIPINJAM, StatusPeminjaman.DIKEMBALIKAN},
            new StatusPeminjaman[] {StatusPeminjaman.DIPINJAM, StatusPeminjaman.TERLAMBAT},
            new StatusPeminjaman[] {StatusPeminjaman.TERLAMBAT, StatusPeminjaman.DIKEMBALIKAN});

    private static Peminjaman denganStatus(StatusPeminjaman status) {
        Peminjaman p = new Peminjaman("P1", new Peminjam("U1", "Budi"), new Ruang("R1", "Ruang A", 30),
                LocalDateTime.of(2026, 11, 20, 9, 0), LocalDateTime.of(2026, 11, 20, 11, 0));
        p.setStatusDariPenyimpanan(status);
        return p;
    }

    private static boolean sah(StatusPeminjaman asal, StatusPeminjaman tujuan) {
        return SAH.stream().anyMatch(s -> s[0] == asal && s[1] == tujuan);
    }

    @Test
    void statusAwalAdalahDiajukan() {
        assertEquals(StatusPeminjaman.DIAJUKAN, denganStatus(StatusPeminjaman.DIAJUKAN).getStatus());
    }

    @Test
    void semuaPerpindahanSahBerhasil() {
        for (StatusPeminjaman[] s : SAH) {
            Peminjaman p = denganStatus(s[0]);
            p.ubahStatus(s[1]);
            assertEquals(s[1], p.getStatus(), s[0] + " -> " + s[1]);
        }
    }

    @Test
    void semuaPerpindahanLainDitolakDanStatusTidakBerubah() {
        for (StatusPeminjaman asal : StatusPeminjaman.values()) {
            for (StatusPeminjaman tujuan : StatusPeminjaman.values()) {
                if (sah(asal, tujuan)) {
                    continue;
                }
                Peminjaman p = denganStatus(asal);
                assertThrows(StatusTidakSahException.class, () -> p.ubahStatus(tujuan), asal + " -> " + tujuan);
                assertEquals(asal, p.getStatus(), "status berubah setelah gagal: " + asal + " -> " + tujuan);
            }
        }
    }

    @Test
    void pesanMenyebutStatusAsalDanTujuan() {
        Peminjaman p = denganStatus(StatusPeminjaman.DIKEMBALIKAN);
        StatusTidakSahException e = assertThrows(StatusTidakSahException.class,
                () -> p.ubahStatus(StatusPeminjaman.DIPINJAM));
        assertTrue(e.getMessage().contains("DIKEMBALIKAN"));
        assertTrue(e.getMessage().contains("DIPINJAM"));
        assertFalse(e.getMessage().contains("TODO"));
    }
}
