package com.mycompany.banacreamery;

import java.util.InputMismatchException;
import java.util.Scanner;
import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BanaCreamery extends Application {

    private TokoBanaCreamery tokoUtama;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblStaffAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarProduk;
    private TextField tfCari;

    public static String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        tokoUtama = new TokoBanaCreamery("BanaCreamery");
        tokoUtama.bukaToko();
        tokoUtama.muatDataDariFile();

        if (tokoUtama.getJumlahProduk() == 0) {
            tokoUtama.tambahMember(new Member("MEM001", "Budi Santoso"));
            tokoUtama.tambahMember(new Member("MEM002", "Siti Aminah"));

            try {
                tokoUtama.tambahProduk(new Gelato("GEL01", "Pistachio Crunch", 30000, 15, 4.2, "Milk-Based"));
                tokoUtama.tambahProduk(new Gelato("GEL02", "Mango Sorbetto", 25000, 20, 0.0, "Water-Based"));
                tokoUtama.tambahProduk(new EsKrimPop("POP01", "Berry Blast Pop", 15000, 30, "Kayu Pinus", true));
                tokoUtama.tambahProduk(new EsKrimPop("POP02", "Matcha Dip", 18000, 12, "Bambu Edible", false));
                tokoUtama.tambahProduk(new Sundae("SUN01", "Choco Lava Delight", 22000, 10, "Oreo & Fudge", 2));
            } catch (Exception e) {
                System.out.println("   [!] Inisialisasi awal gagal: " + e.getMessage());
            }
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("BanaCreamery - Login Staff");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(440);
        primaryStage.setMinHeight(330);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            tokoUtama.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #fefce8;");

        Label lblJudul = new Label("BANACREAMERY");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #854d0e;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun staff (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #713f12;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #ca8a04; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e7e5e4; -fx-text-fill: #292524;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 440, 320);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblStaffAktif.setText("Staff: " + user);
                perbaruiTampilanProduk();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("BanaCreamery - Dashboard Inventaris");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(980);
                primaryStage.setMinHeight(580);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());

        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #a16207; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #ca8a04; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();
        rootDashboard.setStyle("-fx-background-color: #fffdf5;");

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #713f12;");

        Label lblAppTitle = new Label("BANACREAMERY DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: #fef08a; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblStaffAktif = new Label("Staff: -");
        lblStaffAktif.setStyle("-fx-text-fill: #fef9c3; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblStaffAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #fef9c3; -fx-border-color: #fde047; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #854d0e;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #422006;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar produk untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Produk Es Krim Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #854d0e;");

        GridPane gridProduk = new GridPane();
        gridProduk.setHgap(10);
        gridProduk.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Gelato", "Es Krim Pop", "Sundae");
        cbJenis.setValue("Gelato");
        cbJenis.setPrefWidth(230);

        TextField tfKode = new TextField();
        tfKode.setPromptText("Contoh: GEL03");
        tfKode.setPrefWidth(230);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Salted Caramel");
        tfNama.setPrefWidth(230);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 28000");

        TextField tfStok = new TextField();
        tfStok.setPromptText("Contoh: 15");

        Label lblKhusus1 = new Label("Persentase Lemak (%):");
        TextField tfKhusus1 = new TextField();
        tfKhusus1.setPromptText("Contoh: 4.5");

        Label lblKhusus2 = new Label("Base Rasa:");
        TextField tfKhusus2 = new TextField();
        tfKhusus2.setPromptText("Contoh: Milk-Based");

        Button btnTambah = new Button("Tambah Produk");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridProduk.add(new Label("Jenis Produk:"), 0, 0);
        gridProduk.add(cbJenis, 1, 0);
        gridProduk.add(new Label("Kode Produk:"), 0, 1);
        gridProduk.add(tfKode, 1, 1);
        gridProduk.add(new Label("Nama Varian:"), 0, 2);
        gridProduk.add(tfNama, 1, 2);
        gridProduk.add(new Label("Harga Dasar (Rp):"), 0, 3);
        gridProduk.add(tfHarga, 1, 3);
        gridProduk.add(new Label("Jumlah Stok:"), 2, 0);
        gridProduk.add(tfStok, 3, 0);
        gridProduk.add(lblKhusus1, 2, 1);
        gridProduk.add(tfKhusus1, 3, 1);
        gridProduk.add(lblKhusus2, 2, 2);
        gridProduk.add(tfKhusus2, 3, 2);
        gridProduk.add(btnTambah, 3, 3);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama varian untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Varian:"), tfCari);

        taDaftarProduk = new TextArea();
        taDaftarProduk.setEditable(false);
        taDaftarProduk.setWrapText(true);
        taDaftarProduk.setPrefRowCount(8);
        taDaftarProduk.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px; -fx-control-inner-background: #fffef9;");
        VBox.setVgrow(taDaftarProduk, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridProduk, barCari, taDaftarProduk);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f5f5f4; -fx-border-color: #d6d3d1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #44403c;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            String jenis = cbJenis.getValue();
            if ("Gelato".equals(jenis)) {
                lblKhusus1.setText("Persentase Lemak (%):");
                tfKhusus1.setPromptText("Contoh: 4.5");
                lblKhusus2.setText("Base Rasa:");
                tfKhusus2.setPromptText("Contoh: Milk-Based");
            } else if ("Es Krim Pop".equals(jenis)) {
                lblKhusus1.setText("Jenis Stik:");
                tfKhusus1.setPromptText("Contoh: Kayu Pinus");
                lblKhusus2.setText("Coating Cokelat:");
                tfKhusus2.setPromptText("true / false");
            } else {
                lblKhusus1.setText("Jenis Topping:");
                tfKhusus1.setPromptText("Contoh: Choco Chips");
                lblKhusus2.setText("Jumlah Scoop:");
                tfKhusus2.setPromptText("Contoh: 2");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String kode = tfKode.getText().trim();
                String nama = tfNama.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());
                int stok = Integer.parseInt(tfStok.getText().trim());

                if (kode.isEmpty() || nama.isEmpty() || tfKhusus1.getText().trim().isEmpty() || tfKhusus2.getText().trim().isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Gelato".equals(jenis)) {
                    double lemak = Double.parseDouble(tfKhusus1.getText().trim());
                    String base = tfKhusus2.getText().trim();
                    tokoUtama.tambahProduk(new Gelato(kode, nama, harga, stok, lemak, base));
                } else if ("Es Krim Pop".equals(jenis)) {
                    String stik = tfKhusus1.getText().trim();
                    boolean coating = Boolean.parseBoolean(tfKhusus2.getText().trim());
                    tokoUtama.tambahProduk(new EsKrimPop(kode, nama, harga, stok, stik, coating));
                } else {
                    String topping = tfKhusus1.getText().trim();
                    int scoop = Integer.parseInt(tfKhusus2.getText().trim());
                    tokoUtama.tambahProduk(new Sundae(kode, nama, harga, stok, topping, scoop));
                }

                tfKode.clear();
                tfNama.clear();
                tfHarga.clear();
                tfStok.clear();
                tfKhusus1.clear();
                tfKhusus2.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Sukses: Varian \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga, stok, lemak, atau jumlah scoop harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnSimpanFile.setOnAction(event -> {
            tokoUtama.simpanDataKeFile();
            lblStatusBar.setText("Data inventaris & member berhasil disimpan ke data_banacreamery.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanProduk();
            lblStatusBar.setText("Daftar produk berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            tokoUtama.simpanDataKeFile();
            primaryStage.setTitle("BanaCreamery - Login Staff");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(440);
            primaryStage.setMinHeight(330);
            primaryStage.setWidth(440);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarProduk.setText(tokoUtama.cariProdukLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan produk es krim baru ke inventaris.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarProduk.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanProduk();
                lblStatusBar.setText("Double-click terdeteksi: Daftar produk disegarkan.");
            }
        });

        return new Scene(rootDashboard, 1050, 580);
    }

    private void perbaruiTampilanProduk() {
        taDaftarProduk.setText(tokoUtama.getSemuaProdukTeks());
        lblStatistik.setText(
                "Toko: " + tokoUtama.getNamaToko() + "\n"
                + "Total Produk : " + tokoUtama.getJumlahProduk() + "\n"
                + "Total Member : " + tokoUtama.getJumlahMember()
        );
    }

    public static void jalankanCLI() {
        Scanner scanner = new Scanner(System.in);
        
        TokoBanaCreamery tokoUtama = new TokoBanaCreamery("BanaCreamery");
        tokoUtama.bukaToko();

        tokoUtama.muatDataDariFile();

        if (tokoUtama.getJumlahProduk() == 0) {
            tokoUtama.tambahMember(new Member("MEM001", "Budi Santoso"));
            tokoUtama.tambahMember(new Member("MEM002", "Siti Aminah"));

            try {
                tokoUtama.tambahProduk(new Gelato("GEL01", "Pistachio Crunch", 30000, 15, 4.2, "Milk-Based"));
                tokoUtama.tambahProduk(new Gelato("GEL02", "Mango Sorbetto", 25000, 20, 0.0, "Water-Based"));
                tokoUtama.tambahProduk(new EsKrimPop("POP01", "Berry Blast Pop", 15000, 30, "Kayu Pinus", true));
                tokoUtama.tambahProduk(new EsKrimPop("POP02", "Matcha Dip", 18000, 12, "Bambu Edible", false));
                tokoUtama.tambahProduk(new Sundae("SUN01", "Choco Lava Delight", 22000, 10, "Oreo & Fudge", 2));
            } catch (Exception e) {
                System.out.println("   [!] Inisialisasi awal gagal: " + e.getMessage());
            }
        }

        boolean isRunning = true;
        int menuWidth = 100;

        while (isRunning) {
            System.out.println("\n" + "=".repeat(menuWidth));
            System.out.println(centerText("SISTEM MANAJEMEN GELATO & ES KRIM ARTISAN", menuWidth));
            System.out.println(centerText("BANACREAMERY", menuWidth));
            System.out.println("=".repeat(menuWidth));
            System.out.println(" 1. Tambah Data Produk Baru");
            System.out.println(" 2. Tampilkan Seluruh Produk");
            System.out.println(" 3. Cari Produk");
            System.out.println(" 4. Kelola Member Pelanggan");
            System.out.println(" 5. Transaksi Pemesanan Member");
            System.out.println(" 6. Baca File Log Transaksi");
            System.out.println(" 7. Lihat Total Objek Dibuat");
            System.out.println(" 8. Simpan & Keluar dari Sistem");
            System.out.println("-".repeat(menuWidth));
            System.out.print(" Pilihan Menu (1-8): ");

            try {
                int menu = scanner.nextInt();
                scanner.nextLine();

                switch (menu) {
                    case 1:
                        System.out.println("\nTAMBAH PRODUK BARU BANACREAMERY");
                        System.out.println("Pilih Jenis Produk:");
                        System.out.println("1. Gelato (Artisan)");
                        System.out.println("2. Es Krim Pop (Popsicle)");
                        System.out.println("3. Sundae (Deluxe)");
                        System.out.print("Pilihan Subclass (1-3): ");
                        int tipe = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan Kode Produk: ");
                        String kode = scanner.nextLine();
                        System.out.print("Masukkan Nama Varian: ");
                        String nama = scanner.nextLine();
                        System.out.print("Masukkan Harga Dasar (Rp): ");
                        double harga = scanner.nextDouble();
                        System.out.print("Masukkan Jumlah Stok: ");
                        int stok = scanner.nextInt();
                        scanner.nextLine();

                        if (tipe == 1) {
                            System.out.print("Masukkan Persentase Lemak Susu (%): ");
                            double lemak = scanner.nextDouble();
                            scanner.nextLine();
                            System.out.print("Masukkan Base Rasa: ");
                            String base = scanner.nextLine();
                            tokoUtama.tambahProduk(new Gelato(kode, nama, harga, stok, lemak, base));

                        } else if (tipe == 2) {
                            System.out.print("Masukkan Jenis Stik: ");
                            String stik = scanner.nextLine();
                            System.out.print("Apakah menggunakan Coating Cokelat? (true/false): ");
                            boolean coating = scanner.nextBoolean();
                            scanner.nextLine();
                            tokoUtama.tambahProduk(new EsKrimPop(kode, nama, harga, stok, stik, coating));

                        } else if (tipe == 3) {
                            System.out.print("Masukkan Jenis Topping: ");
                            String topping = scanner.nextLine();
                            System.out.print("Masukkan Jumlah Scoop: ");
                            int scoop = scanner.nextInt();
                            scanner.nextLine();
                            tokoUtama.tambahProduk(new Sundae(kode, nama, harga, stok, topping, scoop));

                        } else {
                            System.out.println("   [!] Pilihan jenis produk tidak valid.");
                        }
                        break;

                    case 2:
                        System.out.println("\nDAFTAR INVENTORY PRODUK BANACREAMERY");
                        tokoUtama.lihatSemuaProduk();
                        break;

                    case 3:
                        System.out.println("\nFITUR PENCARIAN PRODUK");
                        System.out.print("Masukkan Kata Kunci Nama Varian: ");
                        String qNama = scanner.nextLine();
                        try {
                            tokoUtama.cariProduk(qNama);
                        } catch (ProdukTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        }
                        break;

                    case 4:
                        System.out.println("\nKELOLA MEMBER PELANGGAN");
                        System.out.println("1. Tambah Member Baru");
                        System.out.println("2. Cari Member via ID");
                        System.out.println("3. Lihat Semua Member");
                        System.out.print("Pilih (1-3): ");
                        int menuMember = scanner.nextInt();
                        scanner.nextLine();

                        if (menuMember == 1) {
                            System.out.print("Masukkan ID Member: ");
                            String id = scanner.nextLine();
                            System.out.print("Masukkan Nama Lengkap: ");
                            String namaMember = scanner.nextLine();
                            tokoUtama.tambahMember(new Member(id, namaMember));
                        } else if (menuMember == 2) {
                            System.out.print("ID Member yang dicari: ");
                            String searchId = scanner.nextLine();
                            tokoUtama.cariMember(searchId);
                        } else if (menuMember == 3) {
                            tokoUtama.lihatSemuaMember();
                        }
                        break;

                    case 5:
                        System.out.println("\nTRANSAKSI PEMESANAN");
                        System.out.print("Masukkan ID Member Pembeli: ");
                        String idMember = scanner.nextLine();
                        
                        Member pemesan = tokoUtama.getMember(idMember);
                        if (pemesan == null) {
                            System.out.println("   [!] Gagal: Member dengan ID tersebut belum terdaftar!");
                        } else if (tokoUtama.getJumlahProduk() == 0) {
                            System.out.println("   [!] Gagal: Belum ada produk yang tersedia!");
                        } else {
                            tokoUtama.lihatSemuaProduk();
                            System.out.print("Pilih Nomor Produk (1-" + tokoUtama.getJumlahProduk() + "): ");
                            int idxProduk = scanner.nextInt() - 1;
                            System.out.print("Masukkan Jumlah Porsi: ");
                            int porsi = scanner.nextInt();
                            scanner.nextLine();

                            if (idxProduk >= 0 && idxProduk < tokoUtama.getJumlahProduk()) {
                                ProdukEsKrim itemDipilih = tokoUtama.getProduk(idxProduk);
                                TransaksiPemesanan.prosesTransaksi(pemesan, itemDipilih, porsi);
                            } else {
                                System.out.println("   [!] Nomor produk tidak valid.");
                            }
                        }
                        break;

                    case 6:
                        tokoUtama.bacaLogTransaksi();
                        break;

                    case 7:
                        System.out.println("\nINFORMASI STATISTIK DIBUAT");
                        System.out.println(" Total Produk Terdaftar Saat Ini : " + tokoUtama.getJumlahProduk());
                        System.out.println(" Total Objek Berhasil Dibuat     : " + ProdukEsKrim.totalProdukBerhasilDibuat + " instansiasi.");
                        break;

                    case 8:
                        System.out.println("\nMenyimpan sesi ke database internal...");
                        tokoUtama.simpanDataKeFile();
                        isRunning = false;
                        System.out.println("\n" + "=".repeat(menuWidth));
                        System.out.println(centerText("Terima kasih telah menggunakan sistem toko BanaCreamery!", menuWidth));
                        System.out.println("=".repeat(menuWidth));
                        break;

                    default:
                        System.out.println("\n   [!] Pilihan menu tidak valid, silakan ulangi.");
                        break;
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[ERROR] Format input tidak valid! Anda harus memasukkan angka.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[ERROR SISTEM] Terjadi kesalahan: " + e.getMessage());
            }
        }
        scanner.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}