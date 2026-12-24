package id.ac.upb.asetpinjam.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.api.umum.Halaman;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Bukti bahwa Halaman generik bekerja untuk tipe data berbeda. */
@Tag("week13")
class HalamanTest {

    @Test
    void mengambilHalamanPertamaDanMenghitungTotal() {
        Halaman<Integer> h = Halaman.dari(List.of(1, 2, 3, 4, 5), 0, 2);
        assertThat(h.isi()).containsExactly(1, 2);
        assertThat(h.total()).isEqualTo(5);
    }

    @Test
    void halamanTerakhirBolehLebihPendek() {
        Halaman<String> h = Halaman.dari(List.of("a", "b", "c"), 1, 2);
        assertThat(h.isi()).containsExactly("c");
    }

    @Test
    void halamanDiLuarBatasMenghasilkanIsiKosong() {
        assertThat(Halaman.dari(List.of(1, 2), 5, 10).isi()).isEmpty();
    }

    @Test
    void ukuranNolDanHalamanNegatifDitolak() {
        assertThatThrownBy(() -> Halaman.dari(List.of(1), 0, 0)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Halaman.dari(List.of(1), -1, 5)).isInstanceOf(IllegalArgumentException.class);
    }
}