package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Minggu 11. Aturan sama dengan JdbcAsetDAO. Peminjam dibaca dengan JOIN pada tabel peminjam,
 * sedangkan Aset dimuat lewat AsetDAO yang diberikan (tidak ada SQL aset di kelas ini).
 */
public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private static final String SQL_SIMPAN = """
            INSERT INTO peminjaman (id, peminjam_id, aset_kode, mulai, selesai, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    private static final String SQL_CARI_BY_ID = """
            SELECT p.id, p.aset_kode, p.mulai, p.selesai, p.status,
                   pm.id AS peminjam_id, pm.nama AS peminjam_nama
            FROM peminjaman p
            JOIN peminjam pm ON pm.id = p.peminjam_id
            WHERE p.id = ?
            """;

    private static final String SQL_PERBARUI_STATUS = "UPDATE peminjaman SET status = ? WHERE id = ?";

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {
        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    /** Peminjam dan aset harus sudah ada di database (foreign key). Jika tidak: DataAksesException. */
    @Override
    public void simpan(Peminjaman peminjaman) {
        if (peminjaman == null) {
            throw new IllegalArgumentException("Peminjaman tidak boleh null");
        }
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_SIMPAN)) {
            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan peminjaman " + peminjaman.getId(), e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        Optional<Baris> baris = bacaBaris(id);
        if (baris.isEmpty()) {
            return Optional.empty();
        }
        Baris b = baris.get();
        Aset aset = asetDao.cariByKode(b.asetKode()).orElseThrow(
                () -> new DataAksesException("Aset " + b.asetKode() + " untuk peminjaman " + id
                        + " tidak ditemukan", null));
        Peminjaman peminjaman = new Peminjaman(b.id(), new Peminjam(b.peminjamId(), b.peminjamNama()),
                aset, b.mulai(), b.selesai());
        peminjaman.setStatusDariPenyimpanan(StatusPeminjaman.valueOf(b.status()));
        return Optional.of(peminjaman);
    }

    /** False jika id tidak ditemukan. Kelas ini hanya menyimpan; aturan perpindahan ada di Peminjaman.ubahStatus. */
    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        if (status == null) {
            throw new IllegalArgumentException("Status tidak boleh null");
        }
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_PERBARUI_STATUS)) {
            ps.setString(1, status.name());
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui status peminjaman " + id, e);
        }
    }

    /** Membaca satu baris dan menutup koneksi SEBELUM aset dimuat, supaya tidak menahan dua koneksi. */
    private Optional<Baris> bacaBaris(String id) {
        try (Connection koneksi = sumberKoneksi.get();
                PreparedStatement ps = koneksi.prepareStatement(SQL_CARI_BY_ID)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Baris(
                        rs.getString("id"),
                        rs.getString("aset_kode"),
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime(),
                        rs.getString("status"),
                        rs.getString("peminjam_id"),
                        rs.getString("peminjam_nama")));
            }
        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari peminjaman " + id, e);
        }
    }

    /** Data mentah satu baris peminjaman beserta peminjamnya. */
    private record Baris(String id, String asetKode, LocalDateTime mulai, LocalDateTime selesai,
            String status, String peminjamId, String peminjamNama) {
    }
}