Minggu 12
 · MD
# Catatan Minggu 12: REST API Dasar dengan Spring Boot
 
## Yang saya kerjakan
Saya mengisi AsetService (buat, cari, semua, hapus), AsetController (POST mengembalikan 201, GET daftar, GET per
kode, DELETE mengembalikan 204), dan satu handler di GlobalExceptionHandler yang memetakan
AsetTidakDitemukanException ke HTTP 404 dengan bentuk KesalahanApi. Objek aset dibuat lewat AsetFactory dari modul
core, lalu disimpan di InMemoryAsetRepository yang disediakan dosen. Saya tidak mengubah InMemoryAsetRepository. 
Tes Minggu12AsetApiTest lulus 6 dari 6.
 
## Keputusan desain
- Controller hanya menerima permintaan HTTP, memanggil AsetService, dan memilih kode status. Tidak ada aturan
  bisnis di controller, supaya mudah diuji dan perubahan aturan cukup dilakukan di service.
- Pemetaan AsetRequest ke atribut AsetFactory memakai switch pada jenis: RUANG memakai kapasitas, LAPTOP memakai
  spesifikasi dan nomorInventaris, ALAT_LAB memakai laboratorium dan tingkatRisiko. Atribut yang null saya
  teruskan apa adanya ke AsetFactory, yang menolaknya dengan IllegalArgumentException. Alasannya, aturan per jenis
  cukup berada di satu tempat (factory) dan tidak diulang di service. Satu kehati-hatian: kapasitas bertipe Integer
  sehingga null harus dikirim sebagai null, bukan teks "null" hasil String.valueOf.
- Di AsetService.buat, objek aset dibuat lebih dulu baru kode ganda dicek. Dengan urutan itu data yang tidak valid
  ditolak sebelum pemeriksaan kode ganda, dan kode yang dicek adalah kode yang benar-benar tersimpan.
- Pengecekan kode ganda (AsetSudahAdaException) sudah saya pasang sekarang. Pemetaan HTTP 409 untuk exception itu
  dan pemetaan 400 untuk data tidak valid saya tunda ke Minggu 13, sesuai pembagian minggu. Sampai saat itu,
  kode ganda dan data tidak valid masih menghasilkan HTTP 500.
- AsetRequest tidak saya ubah. Anotasi validasinya bagian Minggu 13.
 
## Kendala
Perintah mvn tidak dikenali di PowerShell karena Maven belum terpasang, dan perintah winget install Apache.Maven
tidak menemukan paketnya. Situs maven.apache.org juga timeout saat dibuka, sehingga saya mengunduh zip Maven dari
alamat cadangan, mengekstraknya ke C:\tools, lalu mendaftarkannya ke PATH. Setelah itu mvn tetap tidak dikenali
di jendela yang sama karena PATH baru hanya terbaca di terminal baru, jadi saya menyegarkan PATH di sesi itu.
Saya juga menemukan isi PATH lama yang rusak karena dua entri tergabung tanpa titik koma. Setelah Maven berfungsi,
tes Minggu 1 sampai 10 lulus (59 tes, 0 gagal). Saya juga baru sadar minggu-aktif.txt masih berisi 1, sehingga
skrip uji tanpa argumen hanya menjalankan tes Minggu 1. Karena itu saya memakai parameter -Minggu secara manual.
mvn -pl core install saja gagal karena asetpinjam-parent belum terpasang di cache Maven, dan saya memperbaikinya
dengan mvn -pl core -am install -DskipTests.
 
## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic)
- Bagian yang dibantu AI: AsetService, AsetController, GlobalExceptionHandler (handler 404), draf catatan ini, serta
  penjelasan alur controller-service-repository, Optional.orElseThrow, dan stream map. AI juga membantu
  memecahkan masalah instalasi Maven dan PATH di Windows.
- Prompt utama:
  1. Saya menempelkan seluruh panduan tugas dan arsip repo saya, lalu meminta penjelasan dari nol dan apa yang
     harus diperbaiki.
  2. "buatkan kode nya sampai selesai", lalu saya menyempitkannya menjadi "week 12 dulu aja" dengan
     menempelkan spesifikasi docs/minggu-12.md.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: AI awalnya menghasilkan kode yang sudah mencampur
  Minggu 13 (validasi, laporan, pembungkus generik Halaman, endpoint halaman). Saya menolak itu dan meminta hanya
  Minggu 12, supaya setiap minggu dikumpulkan sesuai lingkupnya dan mudah saya jelaskan.
- Satu hal yang saya pahami lebih baik sekarang: mengapa controller tidak boleh berisi logika bisnis. Controller
  hanya mengurus HTTP, sedangkan aturan seperti pengecekan kode ganda berada di service. Dengan begitu aturan
  bisa diuji tanpa server dan tidak tercecer di banyak tempat.