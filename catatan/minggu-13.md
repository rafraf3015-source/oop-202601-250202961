# Catatan Minggu 13: REST API Lanjutan dan Modern OOP

## Yang saya kerjakan
Saya menambah anotasi validasi Jakarta pada AsetRequest (@NotNull pada jenis, @NotBlank pada kode dan nama) dan
@Valid pada parameter AsetController.buat. GlobalExceptionHandler saya lengkapi supaya semua kesalahan memakai
bentuk KesalahanApi: 404 untuk aset tidak ditemukan, 409 untuk kode ganda, 400 untuk validasi gagal (dengan peta
pesan per field), 400 untuk aturan domain yang dilanggar (IllegalArgumentException dari AsetFactory), dan 400 untuk
JSON rusak atau nilai enum yang tidak dikenal. LaporanController.asetPerJenis saya isi dengan stream. Saya juga
membuat pembungkus generik Halaman<T> beserta endpoint GET /api/aset/halaman dan tes HalamanTest.

## Keputusan desain
- Anotasi validasi untuk atribut yang bergantung pada jenis: hanya jenis, kode, dan nama yang diberi anotasi,
  karena ketiganya wajib untuk semua jenis. Kapasitas, spesifikasi, nomorInventaris, laboratorium, dan
  tingkatRisiko tidak diberi @NotNull. Kalau diberi, membuat LAPTOP akan ditolak hanya karena kapasitas kosong,
  padahal kapasitas hanya relevan untuk RUANG. Pemeriksaan per jenis diserahkan ke AsetFactory, dan
  pelanggarannya menjadi IllegalArgumentException yang dipetakan ke HTTP 400.
- Dua jalur menuju 400 sengaja dibedakan. Validasi dasar (field wajib) menghasilkan peta "kesalahan" per field.
  Aturan domain (mis. kapasitas negatif) menghasilkan "pesan" tunggal.
- Pada pemetaan validasi saya memakai putIfAbsent. Kalau satu field melanggar dua aturan sekaligus, hanya pesan
  pertama yang dipakai. Cara ini menghindari exception yang akan muncul jika memakai Collectors.toMap tanpa
  penggabung untuk kunci ganda.
- Handler tambahan untuk HttpMessageNotReadableException saya pasang agar JSON rusak atau jenis yang salah ketik
  (mis. "RUANGAN") tetap menghasilkan KesalahanApi dengan status 400, bukan format error bawaan Spring.
- Laporan: groupingBy menurut nama jenis, lalu counting() menghitung tiap kelompok. Jenis yang belum punya aset
  tidak muncul di hasil.

## Generics: `Halaman<T>`
`Halaman<T>(isi, halaman, ukuran, total)` adalah record generik untuk hasil per halaman. Saya memilihnya karena
pola "potong daftar menjadi halaman" sama untuk data apa pun. Dengan parameter tipe `T`, satu kelas melayani
`Halaman<AsetResponse>` sekarang dan, rencananya, `Halaman<PeminjamanResponse>` di Minggu 14, tanpa menyalin kode.
Tanpa generics saya harus membuat satu kelas per tipe, atau memakai `Object` dan melakukan cast, yang rawan salah
tipe saat program berjalan. Dengan generics, kompilator memastikan semua isi satu halaman bertipe sama. Method
`Halaman.dari(...)` juga generik, sehingga tipenya disimpulkan dari daftar yang diberikan. Saya menulis `HalamanTest`
untuk membuktikan perilakunya pada tipe `Integer` dan `String`, termasuk halaman terakhir yang lebih pendek,
halaman di luar batas, serta ukuran nol dan halaman negatif yang ditolak.

## Kendala
(Isi setelah menjalankan tes: tulis kendala nyata yang kamu temui, atau tulis bahwa tidak ada kendala berarti.)

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic)
- Bagian yang dibantu AI: AsetRequest, perubahan AsetController dan AsetService, GlobalExceptionHandler,
  LaporanController, Halaman beserta HalamanTest, serta draf catatan ini.
- Prompt utama: "minggu 13", setelah Minggu 12 selesai dan lulus tes.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: kode Minggu 13 ini adalah versi yang sebelumnya saya
  tolak karena tercampur dengan Minggu 12. Sekarang dipakai sesuai lingkupnya, dan isi kodenya belum saya ubah.
- Satu hal yang saya pahami lebih baik sekarang: perbedaan dua jenis 400. Validasi @Valid memeriksa bentuk
  permintaan sebelum masuk ke service, sedangkan aturan domain diperiksa oleh AsetFactory di dalam service. Keduanya
  diterjemahkan menjadi bentuk KesalahanApi yang sama oleh satu GlobalExceptionHandler.