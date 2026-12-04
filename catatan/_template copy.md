# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Saya mengisi AsetFactory.buat (pola Factory) dan LayananDenda yang menerima AturanDenda lewat konstruktor
(pola Strategy). Saya juga memasang tes buatan sendiri di folder mahasiswa/ (UbahStatusTest, AjukanTest,
AsetFactoryTest, LayananDendaTest, dan BatasBentrokTest) sehingga jumlahnya 35 tes, melebihi minimal 8.
Laporan singkat saya ada di docs/laporan-minggu-10.md.

## Keputusan desain
- AsetFactory.buat memakai switch pada JenisAset dan memeriksa jumlah atribut sebelum membuat objek.
  Angka yang tidak bisa diubah dan nama tingkat risiko yang tidak dikenal dibungkus menjadi
  IllegalArgumentException dengan pesan yang jelas.
- Validasi kode, nama, kapasitas, dan spesifikasi tidak diulang di factory karena sudah dilakukan oleh
  konstruktor Aset dan subclass-nya, sehingga aturannya tetap berada di satu tempat.
- Nama tingkat risiko dicocokkan persis dengan nama enum (hanya dipotong spasinya), mengikuti spesifikasi.
- LayananDenda hanya mendelegasikan ke AturanDenda yang disuntikkan dan menolak null di konstruktor.

## Kendala
bingung membedakan Factory dan konstruktor biasa, atau bingung mengapa strategi disuntikkan lewat konstruktor.

## Penggunaan AI
- Alat yang dipakai: Claude (Anthropic)
- Bagian yang dibantu AI: AsetFactory.buat, LayananDenda, UbahStatusTest, AjukanTest, AsetFactoryTest,
  LayananDendaTest, draf laporan, dan penjelasan pola Factory dan Strategy.
- Prompt utama:
  1. Saya menempelkan spesifikasi minggu 10 dan meminta dibantu mengerjakan AsetFactory dan LayananDenda.
  2. Saya menanyakan di mana AsetFactoryTest dan LayananDendaTest harus ditaruh, dan apakah semuanya wajib.
  3. Saya menanyakan mengapa tes tidak dijadikan satu berkas saja, atau apakah semuanya perlu ditaruh.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada
- Satu hal yang saya pahami lebih baik sekarang: mengapa dependensi
  disuntikkan lewat konstruktor, atau apa guna Factory.