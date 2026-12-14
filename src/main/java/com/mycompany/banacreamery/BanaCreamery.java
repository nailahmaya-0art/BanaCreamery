package com.mycompany.banacreamery;

import com.mycompany.banacreamery.controller.DashboardController;
import com.mycompany.banacreamery.controller.LoginController;
import com.mycompany.banacreamery.model.*;
import com.mycompany.banacreamery.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Kelas utama (Bootstrapper) aplikasi BanaCreamery berbasis arsitektur MVC.
 * Bertanggung jawab memuat data persisten, menginisialisasi View FXML, dan
 * melakukan Dependency Injection objek Model ke masing-masing Controller.
 *
 * @author Nailah Maya
 * @version 2.0
 */
public class BanaCreamery extends Application {

    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private TokoBanaCreamery tokoUtama;
    private Stage primaryStage;

    // Fungsi utama yang dijalankan saat aplikasi JavaFX pertama kali dimulai
    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.tokoUtama = new TokoBanaCreamery("BanaCreamery");
        this.tokoUtama.bukaToko();

        // Fungsi memuat data inventaris dan member dari berkas persisten (.dat)
        try {
            tokoUtama.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Muat Data",
                    "Gagal Memuat Berkas Awal", e.getMessage());
        }

        // Fungsi mengisi data contoh jika database produk masih kosong
        if (tokoUtama.getJumlahProduk() == 0) {
            inisialisasiDataDefault();
        }

        // Fungsi menangani konfirmasi dan penyimpanan data otomatis saat jendela ditutup
        primaryStage.setOnCloseRequest(event -> {
            event.consume();
            boolean keluar = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup Aplikasi BanaCreamery?",
                    "Semua data akan disimpan otomatis sebelum keluar. Lanjutkan?");
            if (keluar) {
                try {
                    tokoUtama.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan",
                            "Kesalahan Penyimpanan", e.getMessage());
                }
                primaryStage.close();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    // Fungsi mengisi data awal member dan varian produk es krim bawaan
    private void inisialisasiDataDefault() {
        tokoUtama.tambahMember(new Member("MEM001", "Budi Santoso", "budi@email.com"));
        tokoUtama.tambahMember(new Member("MEM002", "Siti Aminah", "siti@email.com"));
        try {
            tokoUtama.tambahProduk(new Gelato("GEL01", "Pistachio Crunch", 30000, 15, 4.2, "Milk-Based"));
            tokoUtama.tambahProduk(new Gelato("GEL02", "Mango Sorbetto", 25000, 20, 0.0, "Water-Based"));
            tokoUtama.tambahProduk(new EsKrimPop("POP01", "Berry Blast Pop", 15000, 30, "Kayu Pinus", true));
            tokoUtama.tambahProduk(new EsKrimPop("POP02", "Matcha Dip", 18000, 12, "Bambu Edible", false));
            tokoUtama.tambahProduk(new Sundae("SUN01", "Choco Lava Delight", 22000, 10, "Oreo & Fudge", 2));
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Inisialisasi Awal",
                    "Sebagian data awal gagal dimuat", e.getMessage());
        }
    }

    // Fungsi memuat halaman LoginView.fxml dan menghubungkan callback keberhasilan login
    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 440, 320);
            // Fungsi mengatur pintasan tombol ESC untuk mereset kolom input login
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("BanaCreamery - Login Staff");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(440);
            primaryStage.setMinHeight(330);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat LoginView.fxml", e.getMessage());
        }
    }

    // Fungsi memuat DashboardView.fxml dan menyuntikkan objek Model ke DashboardController
    private void tampilkanDashboard(String namaStaff) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent rootDashboard = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(tokoUtama, namaStaff, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(rootDashboard, 1050, 660);
            // Fungsi mendaftarkan pintasan Ctrl+S untuk menyimpan data inventaris
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("BanaCreamery - Dashboard Inventaris (MVC)");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(980);
            primaryStage.setMinHeight(620);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Memuat View",
                    "Gagal memuat DashboardView.fxml", e.getMessage());
        }
    }

    // Fungsi titik masuk utama (entry point) program
    public static void main(String[] args) {
        launch(args);
    }
}