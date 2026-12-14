# BanaCreamery — Sistem Manajemen Inventaris & Pemesanan Gelato (JavaFX MVC)

Aplikasi desktop berbasis JavaFX untuk mengelola inventaris varian es krim (`Gelato`, `EsKrimPop`, `Sundae`), registrasi member, serta pencatatan transaksi pemesanan dengan penerapan prinsip **Separation of Concerns (SoC)**, arsitektur **Model-View-Controller (MVC)**, dan persistensi data **File I/O** (`.dat` dan `.txt`).

## Arsitektur Paket (MVC)
- `com.mycompany.banacreamery` — Bootstrapper aplikasi (`Launcher`, `BanaCreamery`) untuk pemuatan data awal dan *Dependency Injection* ke Controller.
- `com.mycompany.banacreamery.model` — Entitas domain (`ProdukEsKrim`, `Gelato`, `EsKrimPop`, `Sundae`, `Member`, `DapurProduksi`), interface (`DapatDinilai`, `DapatDipesan`), exception bisnis, serta manajer data & File I/O (`TokoBanaCreamery`).
- `com.mycompany.banacreamery.view` — Utilitas dialog (`DialogHelper`) dan antarmuka deklaratif FXML di `src/main/resources/fxml/` (`LoginView.fxml`, `DashboardView.fxml`).
- `com.mycompany.banacreamery.controller` — Pengendali interaksi pengguna, validasi input, dan pembaruan View (`LoginController`, `DashboardController`).
- `com.mycompany.banacreamery.test` — Unit & integration test lapisan Model (`ModelTest`).

## Prasyarat Sistem
- Java Development Kit (JDK) 21
- JavaFX SDK 21
- Apache Maven / NetBeans IDE

## Cara Menjalankan Aplikasi & Pengujian
1. Jalankan aplikasi utama melalui Maven:
   `mvn clean javafx:run`
2. Jalankan pengujian terisolasi `ModelTest.java` dengan mengaktifkan opsi VM `-ea` (*Enable Assertions*).
