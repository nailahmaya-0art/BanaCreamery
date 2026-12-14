package com.mycompany.banacreamery.view;

import java.util.*;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

// Kelas utilitas terpusat pada lapisan View untuk menampilkan berbagai dialog JavaFX
public class DialogHelper {

    // Menampilkan dialog Alert standar dengan judul, header, dan isi pesan lengkap
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // Overload tampilkanAlert tanpa teks header (header = null)
    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    // Menampilkan dialog konfirmasi OK/Cancel dan mengembalikan true jika pengguna menekan OK
    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // Menampilkan dialog input teks (TextInputDialog) untuk meminta masukan string dari pengguna
    public static Optional<String> tampilkanInputTeks(String judul, String header, String prompt, String nilaiDefault) {
        TextInputDialog dialog = new TextInputDialog(nilaiDefault);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    // Menampilkan dialog pilihan dropdown (ChoiceDialog) generik dari daftar opsi yang tersedia
    public static <T> Optional<T> tampilkanPilihan(String judul, String header, String prompt, T nilaiDefault, List<T> opsi) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiDefault, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}