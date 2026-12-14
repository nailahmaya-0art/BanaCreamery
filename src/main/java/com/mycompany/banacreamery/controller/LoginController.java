package com.mycompany.banacreamery.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Mengendalikan interaksi pengguna dan validasi autentikasi pada halaman Login.
 *
 * @author Nailah Maya
 * @version 2.0
 */
public class LoginController {

    // Konstanta kredensial akun staff dan styling antarmuka halaman login
    private static final String USERNAME_STAFF = "admin";
    private static final String PASSWORD_STAFF = "1234";
    private static final String STYLE_BTN_NORMAL =
            "-fx-background-color: #d97706; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_BTN_HOVER =
            "-fx-background-color: #b45309; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_INFO_DEFAULT = "-fx-font-size: 11px; -fx-text-fill: #78350f;";
    private static final String STYLE_INFO_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String STYLE_INFO_SHORTCUT = "-fx-font-size: 11px; -fx-text-fill: #0284c7;";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblInfoLogin;

    private Consumer<String> onLoginSuccess;

    /**
     * Menginisialisasi efek hover tombol saat tampilan Login dimuat.
     */
    @FXML
    public void initialize() {
        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(STYLE_BTN_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(STYLE_BTN_NORMAL));
    }

    /**
     * Menyuntikkan callback perpindahan halaman ketika autentikasi berhasil.
     *
     * @param onLoginSuccess aksi yang dijalankan dengan membawa nama staff aktif
     */
    public void setOnLoginSuccess(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    // Memverifikasi kecocokan username & password lalu meneruskan nama staff ke Dashboard
    @FXML
    private void handleLogin() {
        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText();
        if (user.equalsIgnoreCase(USERNAME_STAFF) && pass.equals(PASSWORD_STAFF)) {
            bersihkanField("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.", STYLE_INFO_DEFAULT);
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } else {
            lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
            lblInfoLogin.setStyle(STYLE_INFO_ERROR);
        }
    }

    // Mengosongkan input username dan password saat tombol Reset diklik
    @FXML
    private void handleReset() {
        bersihkanField("Form login telah dibersihkan.", STYLE_INFO_DEFAULT);
    }

    /**
     * Membersihkan kolom input melalui pintasan keyboard ESC.
     */
    public void handleShortcutReset() {
        bersihkanField("Shortcut [ESC] ditekan: Form direset.", STYLE_INFO_SHORTCUT);
    }

    // Helper untuk mereset teks field sekaligus memperbarui pesan dan warna label info
    private void bersihkanField(String pesanInfo, String styleInfo) {
        tfUsername.clear();
        pfPassword.clear();
        lblInfoLogin.setText(pesanInfo);
        lblInfoLogin.setStyle(styleInfo);
    }
}