package id.ac.upb.asetpinjam.mahasiswa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Test;

/** Tes saya untuk AsetFactory.buat: hasil benar per jenis dan penolakan masukan yang salah. */
class AsetFactoryTest {

    private static final String RISIKO = TingkatRisiko.values()[0].name();

    @Test
    void membuatRuangDenganKapasitasDariTeks() {
        Aset aset = AsetFactory.buat(JenisAset.RUANG, "R1", "Ruang A", "30");

        assertTrue(aset instanceof Ruang);
        assertEquals(30, ((Ruang) aset).getKapasitas());
        assertEquals(JenisAset.RUANG, aset.getJenis());
    }

    @Test
    void membuatLaptopDenganSpesifikasiDanNomorInventaris() {
        Aset aset = AsetFactory.buat(JenisAset.LAPTOP, "L1", "Laptop 1", "i5 16GB", "INV-1");

        assertTrue(aset instanceof Laptop);
        assertEquals("i5 16GB", ((Laptop) aset).getSpesifikasi());
        assertEquals("INV-1", ((Laptop) aset).getNomorInventaris());
    }

    @Test
    void membuatAlatLabDenganTingkatRisikoDariNamaEnum() {
        Aset aset = AsetFactory.buat(JenisAset.ALAT_LAB, "A1", "Mikroskop", "Lab Biologi", RISIKO);

        assertTrue(aset instanceof AlatLab);
        assertEquals("Lab Biologi", ((AlatLab) aset).getLaboratorium());
        assertEquals(TingkatRisiko.valueOf(RISIKO), ((AlatLab) aset).getTingkatRisiko());
    }

    @Test
    void jenisNullDitolak() {
        assertThrows(IllegalArgumentException.class, () -> AsetFactory.buat(null, "R1", "Ruang A", "30"));
    }

    @Test
    void jumlahAtributKurangDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.LAPTOP, "L1", "Laptop 1", "i5 16GB"));
    }

    @Test
    void jumlahAtributBerlebihDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.RUANG, "R1", "Ruang A", "30", "lantai 2"));
    }

    @Test
    void kapasitasBukanAngkaDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.RUANG, "R1", "Ruang A", "banyak"));
    }

    @Test
    void kapasitasNolAtauNegatifDitolak() {
        assertThrows(IllegalArgumentException.class, () -> AsetFactory.buat(JenisAset.RUANG, "R1", "Ruang A", "0"));
        assertThrows(IllegalArgumentException.class, () -> AsetFactory.buat(JenisAset.RUANG, "R1", "Ruang A", "-5"));
    }

    @Test
    void tingkatRisikoTidakDikenalDitolak() {
        assertThrows(IllegalArgumentException.class,
                () -> AsetFactory.buat(JenisAset.ALAT_LAB, "A1", "Mikroskop", "Lab Biologi", "TIDAK_ADA"));
    }

    @Test
    void validasiKodeDariAsetTetapBerlakuLewatFactory() {
        assertThrows(IllegalArgumentException.class, () -> AsetFactory.buat(JenisAset.RUANG, " ", "Ruang A", "30"));
    }
}
