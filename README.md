BanaCreamery — Sistem Manajemen Inventaris & Pemesanan Es Krim Artisan

Aplikasi desktop berbasis JavaFX yang dirancang untuk mengelola stok varian es krim (Gelato, EsKrimPop, dan Sundae), pendaftaran member pelanggan, serta pencatatan transaksi penjualan secara terpadu. Sistem ini dibangun menggunakan arsitektur Model-View-Controller (MVC) agar pemisahan antara tampilan antarmuka, alur interaksi pengguna, dan logika penyimpanan data tetap terstruktur serta mudah dikembangkan.

Fitur Utama Aplikasi
1. Autentikasi Staff: Halaman login dengan validasi akun (default: admin / 1234) serta pintasan keyboard Enter untuk masuk dan ESC untuk mereset kolom input.
2. Manajemen Inventaris Produk: Penambahan varian es krim dengan spesifikasi dinamis sesuai jenis produk, pencarian instan (Live Search), pembaruan stok, dan tampilan detail produk.
3. Manajemen Keanggotaan (Member): Pendaftaran member baru dengan validasi format ID (MEM000) dan alamat email, serta pencegahan duplikasi data.
4. Transaksi dan Log Otomatis: Pemrosesan pesanan yang langsung memotong stok produk secara otomatis, menampilkan struk pembayaran, dan mencatat riwayat transaksi ke berkas teks (log_transaksi.txt).
5. Penyimpanan Permanen (File I/O): Penyimpanan dan pemuatan ulang seluruh data inventaris serta member ke dalam berkas biner (data_banacreamery.dat) menggunakan pintasan Ctrl + S atau tombol simpan.

Struktur Paket (Arsitektur MVC)
1. com.mycompany.banacreamery: Titik awal eksekusi aplikasi (Launcher dan BanaCreamery) yang mengatur perpindahan halaman serta penyuntikan data Model ke Controller.
2. com.mycompany.banacreamery.model: Lapisan data dan aturan bisnis yang berisi kelas induk abstrak ProdukEsKrim, kelas turunan (Gelato, EsKrimPop, Sundae), entitas pendukung (Member, TransaksiPemesanan, DapurProduksi), antarmuka (DapatDinilai, DapatDipesan), exception khusus, serta pengelola data utama TokoBanaCreamery.
3. com.mycompany.banacreamery.view: Pengelola komponen antarmuka, meliputi kelas utilitas dialog (DialogHelper) dan berkas desain tampilan FXML di dalam folder src/main/resources/fxml/ (LoginView.fxml dan DashboardView.fxml).
4. com.mycompany.banacreamery.controller: Pengendali aksi pengguna dan validasi formulir untuk masing-masing tampilan (LoginController dan DashboardController).
5. com.mycompany.banacreamery.test: Kumpulan skenario pengujian terisolasi pada kelas ModelTest untuk memverifikasi logika bisnis dan operasi File I/O tanpa membuka antarmuka grafis.

Kebutuhan Sistem
1. Java Development Kit (JDK) versi 21
2. JavaFX SDK versi 21
3. Apache Maven dan NetBeans IDE

Panduan Menjalankan Aplikasi dan Pengujian
1. Membuka Aplikasi Utama: Jalankan proyek BanaCreamery melalui NetBeans (tombol Run Project) atau jalankan perintah "mvn clean javafx:run" di terminal pada direktori utama proyek.
2. Masuk ke Sistem: Gunakan akun bawaan dengan Username "admin" dan Password "1234".
3. Menjalankan Pengujian Model: Buka berkas ModelTest.java pada paket test, pastikan opsi VM -ea (Enable Assertions) aktif di pengaturan proyek, lalu klik kanan dan pilih Run File untuk melihat hasil pengujian di panel Output.