# Catatan Minggu 11: Persistensi Data (DAO dan JDBC)

## Yang saya kerjakan
Saya mengisi JdbcAsetDAO (simpan, cariByKode, semua, perbarui, hapus) dan JdbcPeminjamanDAO (simpan, cariById,
perbaruiStatus). Semua query memakai PreparedStatement dan try-with-resources, dan SQLException dibungkus
DataAksesException. Objek aset dibuat dari baris database lewat AsetFactory. Saya juga menyiapkan database
PostgreSQL dengan Docker dan mengatur variabel lingkungan DB_URL, DB_USER, DB_PASSWORD.

## Keputusan desain
- Hierarki aset disimpan di satu tabel aset, dengan kolom jenis dan kolom atribut khusus yang boleh NULL.
  Skema dari dosen tidak saya ubah. Alasan dan kekurangannya ada di docs/asumsi.md.
- Status dan kondisi aset disimpan dan dipasang kembali setelah AsetFactory membuat objeknya.
- cariById pada JdbcPeminjamanDAO memakai JOIN untuk peminjam, lalu memuat aset lewat AsetDAO. Koneksi
  pertama ditutup sebelum memanggil AsetDAO.
- JdbcPeminjamanDAO menerima AsetDAO lewat konstruktor, bukan membuatnya sendiri. Itu penerapan DIP.
- Seluruh SQL berada di kelas DAO. Kelas lain tidak mengenal SQL.

## Kendala
Docker atau variabel lingkungan belum terbaca sehingga tes DAO dilewati

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic)
- Bagian yang dibantu AI: JdbcAsetDAO, JdbcPeminjamanDAO, draf catatan dan laporan, serta penjelasan DAO,
  JDBC, PreparedStatement, dan try-with-resources.
- Prompt utama:
  1. Saya menempelkan spesifikasi minggu 11 dan meminta dibantu mengerjakan.
  2. Saya menempelkan skema SQL, interface AsetDAO, dan kelas yang sudah ada, supaya kode cocok dengan skema.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada
- Satu hal yang saya pahami lebih baik sekarang: mengapa input tidak boleh
  digabung ke string SQL, atau mengapa koneksi harus ditutup otomatis.