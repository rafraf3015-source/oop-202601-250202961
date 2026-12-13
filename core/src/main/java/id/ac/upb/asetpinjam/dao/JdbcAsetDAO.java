package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11: implementasi JDBC untuk aset. Semua SQL memakai PreparedStatement (input tidak pernah
 * digabung ke string SQL), semua resource ditutup dengan try-with-resources, dan SQLException
 * dibungkus DataAksesException. Objek dibuat dari baris database lewat AsetFactory.
 *
 * <p>Hierarki Aset disimpan di SATU tabel "aset": kolom jenis menentukan subclass, dan kolom
 * atribut khusus (kapasitas, spesifikasi, dst.) bernilai NULL bila tidak dipakai jenis itu.
 */
public class JdbcAsetDAO implements AsetDAO {

    private static final String SQL_SIMPAN = """
            INSERT INTO aset (kode, nama, jenis, status, kondisi, kapasitas, spesifikasi,
                              nomor_inventaris, laboratorium, tingkat_risiko)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_CARI_BY_KODE = """
            SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi,
                   nomor_inventaris, laboratorium, tingkat_risiko
            FROM aset WHERE kode = ?
            """;

    private static final String SQL_SEMUA = """
            SELECT kode, nama, jenis, status, kondisi, kapasitas, spesifikasi,
                   nomor_inventaris, laboratorium, tingkat_risiko
            FROM aset ORDER BY kode
            """;

    private static final String SQL_PERBARUI = "UPDATE aset SET nama = ?, status = ?, kondisi = ? WHERE kode = ?";

    private static final String SQL_HAPUS = "DELETE FROM aset WHERE kode = ?";

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, aset.getKode());
            ps.setString(2, aset.getNama());
            ps.setString(3, aset.getJenis().name());
            ps.setString(4, aset.getStatus().name());
            ps.setString(5, aset.getKondisi().name());
            isiAtributKhusus(ps, aset);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset " + aset.getKode(), e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_CARI_BY_KODE)) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(dariBaris(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset " + kode, e);
        }
    }

    @Override
    public List<Aset> semua() {
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_SEMUA);
                ResultSet rs = ps.executeQuery()) {
            List<Aset> hasil = new ArrayList<>();
            while (rs.next()) {
                hasil.add(dariBaris(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal membaca semua aset", e);
        }
    }

    /** Memperbarui nama, status, dan kondisi. Jika kode tidak ada, tidak ada yang berubah. */
    @Override
    public void perbarui(Aset aset) {
        if (aset == null) {
            throw new IllegalArgumentException("Aset tidak boleh null");
        }
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_PERBARUI)) {
            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset " + aset.getKode(), e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_HAPUS)) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset " + kode, e);
        }
    }

    /** Mengisi kolom 6-10 (atribut khusus). Kolom yang tidak dipakai jenis ini diisi NULL. */
    private static void isiAtributKhusus(PreparedStatement ps, Aset aset) throws SQLException {
        ps.setNull(6, Types.INTEGER);
        ps.setNull(7, Types.VARCHAR);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);
        switch (aset.getJenis()) {
            case RUANG -> ps.setInt(6, ((Ruang) aset).getKapasitas());
            case LAPTOP -> {
                Laptop laptop = (Laptop) aset;
                ps.setString(7, laptop.getSpesifikasi());
                ps.setString(8, laptop.getNomorInventaris());
            }
            case ALAT_LAB -> {
                AlatLab alat = (AlatLab) aset;
                ps.setString(9, alat.getLaboratorium());
                ps.setString(10, alat.getTingkatRisiko().name());
            }
            default -> throw new IllegalArgumentException("Jenis aset tidak dikenal: " + aset.getJenis());
        }
    }

    /** Membuat objek Aset dari satu baris hasil query memakai AsetFactory. */
    private static Aset dariBaris(ResultSet rs) throws SQLException {
        JenisAset jenis = JenisAset.valueOf(rs.getString("jenis"));
        String[] atribut = switch (jenis) {
            case RUANG -> new String[] {String.valueOf(rs.getInt("kapasitas"))};
            case LAPTOP -> new String[] {rs.getString("spesifikasi"), rs.getString("nomor_inventaris")};
            case ALAT_LAB -> new String[] {rs.getString("laboratorium"), rs.getString("tingkat_risiko")};
            default -> throw new IllegalStateException("Jenis aset tidak dikenal: " + jenis);
        };
        Aset aset = AsetFactory.buat(jenis, rs.getString("kode"), rs.getString("nama"), atribut);
        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));
        return aset;
    }
}