package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Ruang;
import org.junit.jupiter.api.Test;

/** Tes saya untuk LayananDenda (Strategy): aturan disuntikkan, dipakai, dan bisa diganti. */
class LayananDendaTest {

    private static final Aset RUANG = new Ruang("R1", "Ruang A", 30);

    @Test
    void aturanNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> new LayananDenda(null));
    }

    @Test
    void memakaiAturanYangDisuntikkan() {
        AturanDenda tetap = (aset, hari) -> 123L;

        assertEquals(123L, new LayananDenda(tetap).hitung(RUANG, 5));
    }

    @Test
    void aturanBeda_hasilBedaTanpaMengubahLayanan() {
        LayananDenda murah = new LayananDenda((aset, hari) -> hari * 10L);
        LayananDenda mahal = new LayananDenda((aset, hari) -> hari * 1000L);

        assertEquals(30L, murah.hitung(RUANG, 3));
        assertEquals(3000L, mahal.hitung(RUANG, 3));
    }

    @Test
    void denganDendaFlatSamaDenganHitungDendaAset() {
        assertEquals(RUANG.hitungDenda(4), new LayananDenda(new DendaFlat()).hitung(RUANG, 4));
    }
}
