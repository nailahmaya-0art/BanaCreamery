package com.mycompany.banacreamery;

import java.util.*;
import javafx.scene.input.*;
import javafx.scene.control.*;
import javafx.fxml.FXML;
import java.time.LocalDate;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert.AlertType;

public class DashboardController {

    private TokoBanaCreamery tokoUtama;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulToko;
    @FXML private Label lblStaffAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenisProduk;
    @FXML private RadioButton rbGelato;
    @FXML private RadioButton rbEsKrimPop;
    @FXML private RadioButton rbSundae;

    @FXML private TextField tfKode;
    @FXML private Label lblErrorKode;
    @FXML private TextField tfNama;
    @FXML private Label lblErrorNama;
    @FXML private ComboBox<String> cbKategoriRasa;
    @FXML private Label lblErrorKategori;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblErrorStok;
    @FXML private DatePicker dpTanggalProduksi;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus1;
    @FXML private TextField tfKhusus1;
    @FXML private Label lblErrorKhusus1;
    @FXML private Label lblKhusus2;
    @FXML private TextField tfKhusus2;
    @FXML private Label lblErrorKhusus2;
    @FXML private TextArea taDeskripsi;
    @FXML private CheckBox chkTersedia;

    @FXML private TextField tfCariProduk;
    @FXML private ListView<String> lvProduk;

    @FXML private TextField tfIdMember;
    @FXML private Label lblErrorIdMember;
    @FXML private TextField tfNamaMember;
    @FXML private Label lblErrorNamaMember;
    @FXML private TextField tfEmailMember;
    @FXML private Label lblErrorEmailMember;
    @FXML private CheckBox chkSetujuMember;
    @FXML private Label lblErrorSetuju;
    @FXML private ListView<String> lvMember;

    @FXML private TextField tfIdMemberBeli;
    @FXML private ComboBox<String> cbPilihProduk;
    @FXML private TextField tfJumlahPorsi;
    @FXML private DatePicker dpTanggalTransaksi;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbKategoriRasa.getItems().addAll("Signature", "Fruity & Sorbet", "Chocolate & Nut", "Matcha & Tea", "Seasonal");
        dpTanggalProduksi.setValue(LocalDate.now());
        dpTanggalTransaksi.setValue(LocalDate.now());
    }

    public void initData(TokoBanaCreamery toko, String namaStaff, Runnable onLogout) {
        this.tokoUtama = toko;
        this.onLogoutCallback = onLogout;

        lblJudulToko.setText(tokoUtama.getNamaToko().toUpperCase() + " DASHBOARD");
        lblStaffAktif.setText("Staff: " + namaStaff);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbGelato.isSelected()) {
            lblKhusus1.setText("Persentase Lemak (%):");
            tfKhusus1.setPromptText("Contoh: 4.5");
            lblKhusus2.setText("Base Rasa:");
            tfKhusus2.setPromptText("Contoh: Milk-Based");
        } else if (rbEsKrimPop.isSelected()) {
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
        lblErrorKhusus1.setText("");
        tfKhusus1.setStyle("");
        lblErrorKhusus2.setText("");
        tfKhusus2.setStyle("");
    }

    @FXML
    private void handleAksiProduk(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahProduk".equals(sumber.getId())) {
            prosesTambahProduk();
        } else if ("btnResetProduk".equals(sumber.getId())) {
            resetFormProduk();
            lblStatusBar.setText("Form produk berhasil dibersihkan.");
        }
    }

    @FXML
    private void handleKeyFormProduk(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahProduk();
        }
    }

    private void prosesTambahProduk() {
        bersihkanErrorProduk();
        boolean isValid = true;

        String kode = tfKode.getText().trim().toUpperCase();
        String nama = tfNama.getText().trim();
        String kategori = cbKategoriRasa.getValue();
        String teksHarga = tfHarga.getText().trim();
        String teksStok = tfStok.getText().trim();
        LocalDate tglProduksi = dpTanggalProduksi.getValue();
        String khusus1 = tfKhusus1.getText().trim();
        String khusus2 = tfKhusus2.getText().trim();

        if (kode.isEmpty()) {
            setErrorField(tfKode, lblErrorKode, "Kode produk wajib diisi.");
            isValid = false;
        } else if (!kode.matches("^[A-Z]{3}\\d{2}$")) {
            setErrorField(tfKode, lblErrorKode, "Format kode harus 3 huruf & 2 angka (cth: GEL03).");
            isValid = false;
        } else if (tokoUtama.isKodeProdukTerdaftar(kode)) {
            setErrorField(tfKode, lblErrorKode, "Kode " + kode + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNama, lblErrorNama, "Nama varian wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNama, lblErrorNama, "Nama varian minimal 3 karakter.");
            isValid = false;
        }

        if (kategori == null) {
            cbKategoriRasa.setStyle("-fx-border-color: #dc2626;");
            lblErrorKategori.setText("Pilih salah satu kategori rasa.");
            isValid = false;
        }

        if (tglProduksi == null) {
            dpTanggalProduksi.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal produksi wajib dipilih.");
            isValid = false;
        } else if (tglProduksi.isAfter(LocalDate.now())) {
            dpTanggalProduksi.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal produksi tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga dasar wajib diisi.");
            isValid = false;
        }
        if (teksStok.isEmpty()) {
            setErrorField(tfStok, lblErrorStok, "Jumlah stok wajib diisi.");
            isValid = false;
        }
        if (khusus1.isEmpty()) {
            setErrorField(tfKhusus1, lblErrorKhusus1, "Atribut wajib diisi.");
            isValid = false;
        }
        if (khusus2.isEmpty()) {
            setErrorField(tfKhusus2, lblErrorKhusus2, "Atribut wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Produk Belum Valid",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        try {
            double harga = Double.parseDouble(teksHarga);
            int stok = Integer.parseInt(teksStok);

            if (harga <= 0) {
                throw new IllegalArgumentException("Harga dasar harus lebih dari Rp 0.");
            }
            if (stok < 0) {
                throw new IllegalArgumentException("Jumlah stok tidak boleh bernilai negatif.");
            }

            ProdukEsKrim produkBaru;
            if (rbGelato.isSelected()) {
                double lemak = Double.parseDouble(khusus1);
                produkBaru = new Gelato(kode, nama, harga, stok, lemak, khusus2);
            } else if (rbEsKrimPop.isSelected()) {
                if (!khusus2.equalsIgnoreCase("true") && !khusus2.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("Coating Cokelat harus diisi 'true' atau 'false'.");
                }
                boolean coating = Boolean.parseBoolean(khusus2);
                produkBaru = new EsKrimPop(kode, nama, harga, stok, khusus1, coating);
            } else {
                int scoop = Integer.parseInt(khusus2);
                produkBaru = new Sundae(kode, nama, harga, stok, khusus1, scoop);
            }

            produkBaru.setKategoriRasa(kategori);
            produkBaru.setTanggalProduksi(tglProduksi);
            produkBaru.setDeskripsi(taDeskripsi.getText().trim());
            produkBaru.setTersedia(chkTersedia.isSelected());

            tokoUtama.tambahProduk(produkBaru);
            resetFormProduk();
            refreshSemuaTampilan();

            lblStatusBar.setText("Varian \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Produk baru berhasil ditambahkan ke inventaris " + tokoUtama.getNamaToko() + ".");

        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Pastikan harga, stok, lemak/scoop berupa angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Harga, Stok, Lemak, atau Scoop hanya boleh diisi angka valid.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Input Tidak Sesuai Ketentuan", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Produk", e.getMessage());
        }
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListProduk(tfCariProduk.getText());
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCariProduk.getText() + "\"");
    }

    @FXML
    private void handleKlikDaftarProduk(MouseEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        ProdukEsKrim terpilih = tokoUtama.getProduk(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Varian Produk",
                    terpilih.getNamaVarian() + " (" + terpilih.getKodeProduk() + ")",
                    terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol bawah untuk Stok/Hapus.",
                    terpilih.getNamaVarian(), event.getX(), event.getY()));
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Varian (Exact)", "Pencarian Nama Varian",
                "Masukkan nama lengkap varian es krim:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Nama pencarian tidak boleh kosong.");
                return;
            }
            try {
                ProdukEsKrim ditemukan = tokoUtama.cariProdukObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Varian Ditemukan",
                        ditemukan.getNamaVarian(), ditemukan.getDetailLengkap());
            } catch (ProdukTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    @FXML
    private void handleUbahStok(ActionEvent event) {
        try {
            int idxList = lvProduk.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu produk pada daftar sebelum menambah stok.");
            }
            ProdukEsKrim terpilih = tokoUtama.getProduk(indeksTampil.get(idxList));

            List<Integer> pilihanTambahStok = List.of(5, 10, 15, 20, 30);
            Optional<Integer> hasilStok = DialogHelper.tampilkanPilihan(
                    "Restock Inventaris", "Tambah Stok untuk: " + terpilih.getNamaVarian(),
                    "Pilih jumlah penambahan stok:", 10, pilihanTambahStok);

            hasilStok.ifPresent(tambahan -> {
                terpilih.setStok(terpilih.getStok() + tambahan);
                refreshSemuaTampilan();
                lblStatusBar.setText("Stok \"" + terpilih.getNamaVarian() + "\" ditambah +" + tambahan + ".");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Stok Diperbarui",
                        "Stok " + terpilih.getNamaVarian() + " sekarang menjadi " + terpilih.getStok() + " porsi.");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    @FXML
    private void handleHapusProduk(ActionEvent event) {
        int idxList = lvProduk.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih produk yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        ProdukEsKrim target = tokoUtama.getProduk(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Produk: " + target.getNamaVarian() + " (" + target.getKodeProduk() + ")",
                "Apakah Anda yakin ingin menghapus varian ini secara permanen?");

        if (setuju) {
            tokoUtama.hapusProduk(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Varian \"" + target.getNamaVarian() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data produk berhasil dihapus.");
        }
    }

    @FXML
    private void handleAksiMember(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnResetMember".equals(sumber.getId())) {
            resetFormMember();
            return;
        }

        bersihkanErrorMember();
        boolean isValid = true;

        String id = tfIdMember.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        if (id.isEmpty()) {
            setErrorField(tfIdMember, lblErrorIdMember, "ID Member wajib diisi.");
            isValid = false;
        } else if (!id.matches("^MEM\\d{3}$")) {
            setErrorField(tfIdMember, lblErrorIdMember, "Format ID harus 'MEM' diikuti 3 angka (cth: MEM003).");
            isValid = false;
        } else if (tokoUtama.isIdMemberTerdaftar(id)) {
            setErrorField(tfIdMember, lblErrorIdMember, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        if (nama.isEmpty()) {
            setErrorField(tfNamaMember, lblErrorNamaMember, "Nama lengkap wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaMember, lblErrorNamaMember, "Nama minimal 3 karakter.");
            isValid = false;
        }

        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmailMember, lblErrorEmailMember, "Format email tidak valid (cth: andi@email.com).");
            isValid = false;
        }

        if (!chkSetujuMember.isSelected()) {
            lblErrorSetuju.setText("Wajib menyetujui syarat & ketentuan loyalti.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Member Gagal",
                    "Periksa kembali kolom ID Member, Nama, Email, dan persetujuan.");
            return;
        }

        tokoUtama.tambahMember(new Member(id, nama, email));
        resetFormMember();
        refreshSemuaTampilan();
        lblStatusBar.setText("Member baru terdaftar: " + nama + " (" + id + ")");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                "Member " + nama + " berhasil didaftarkan ke sistem.");
    }

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        String idMember = tfIdMemberBeli.getText().trim().toUpperCase();
        int idxProduk = cbPilihProduk.getSelectionModel().getSelectedIndex();
        String teksPorsi = tfJumlahPorsi.getText().trim();
        LocalDate tglTransaksi = dpTanggalTransaksi.getValue();

        if (idMember.isEmpty() || idxProduk < 0 || teksPorsi.isEmpty() || tglTransaksi == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID Member, pilihan produk, jumlah porsi, dan tanggal transaksi.");
            return;
        }

        Member pembeli = tokoUtama.getMember(idMember);
        if (pembeli == null) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Member Tidak Ditemukan",
                    "ID Member \"" + idMember + "\" belum terdaftar. Daftarkan di tab Manajemen Member terlebih dahulu.");
            return;
        }

        ProdukEsKrim item = tokoUtama.getProduk(idxProduk);
        if (!item.isTersedia()) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Produk Tidak Tersedia",
                    "Varian \"" + item.getNamaVarian() + "\" berstatus tidak tersedia di etalase.");
            return;
        }

        try {
            int porsi = Integer.parseInt(teksPorsi);
            String struk = TransaksiPemesanan.prosesTransaksiGUI(pembeli, item, porsi, tglTransaksi);
            refreshSemuaTampilan();
            tfJumlahPorsi.clear();
            lblStatusBar.setText("Transaksi berhasil dicatat untuk member " + pembeli.getNamaMember() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pemesanan",
                    "Transaksi Berhasil", struk);
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Input", "Jumlah porsi harus berupa angka bulat.");
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Transaksi Gagal", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(tokoUtama.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Gerai",
                "Masukkan nama gerai baru:", tokoUtama.getNamaToko());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama toko minimal 3 karakter.");
            } else {
                tokoUtama.setNamaToko(namaBaru.trim());
                lblJudulToko.setText(tokoUtama.getNamaToko().toUpperCase() + " DASHBOARD");
                lblStatusBar.setText("Nama toko diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        tokoUtama.simpanDataKeFile();
        lblStatusBar.setText("Data inventaris & member berhasil disimpan ke data_banacreamery.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data produk dan member telah disimpan ke data_banacreamery.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            tokoUtama.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    private void refreshSemuaTampilan() {
        muatListProduk(tfCariProduk.getText());

        lvMember.getItems().clear();
        for (Member m : tokoUtama.getDaftarMember()) {
            lvMember.getItems().add(m.getIdMember() + " — " + m.getNamaMember() + " (" + m.getEmail() + ")");
        }

        cbPilihProduk.getItems().clear();
        for (ProdukEsKrim p : tokoUtama.getDaftarProduk()) {
            cbPilihProduk.getItems().add(p.getKodeProduk() + " - " + p.getNamaVarian() + " (Stok: " + p.getStok() + ")");
        }

        taLogTransaksi.setText(tokoUtama.bacaLogTransaksiTeks());
        lblStatistik.setText("Produk: " + tokoUtama.getJumlahProduk() + " | Member: " + tokoUtama.getJumlahMember());
    }

    private void muatListProduk(String filter) {
        lvProduk.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<ProdukEsKrim> semua = tokoUtama.getDaftarProduk();

        for (int i = 0; i < semua.size(); i++) {
            ProdukEsKrim p = semua.get(i);
            if (kunci.isEmpty() || p.getNamaVarian().toLowerCase().contains(kunci) || p.getKodeProduk().toLowerCase().contains(kunci)) {
                lvProduk.getItems().add((indeksTampil.size() + 1) + ". " + p.getInfoTeks() + " [" + p.getKategoriRasa() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorProduk() {
        tfKode.setStyle("");            lblErrorKode.setText("");
        tfNama.setStyle("");            lblErrorNama.setText("");
        cbKategoriRasa.setStyle("");    lblErrorKategori.setText("");
        tfHarga.setStyle("");           lblErrorHarga.setText("");
        tfStok.setStyle("");            lblErrorStok.setText("");
        dpTanggalProduksi.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus1.setStyle("");         lblErrorKhusus1.setText("");
        tfKhusus2.setStyle("");         lblErrorKhusus2.setText("");
    }

    private void resetFormProduk() {
        bersihkanErrorProduk();
        tfKode.clear();
        tfNama.clear();
        tfHarga.clear();
        tfStok.clear();
        tfKhusus1.clear();
        tfKhusus2.clear();
        taDeskripsi.clear();
        dpTanggalProduksi.setValue(LocalDate.now());
        chkTersedia.setSelected(true);
    }

    private void bersihkanErrorMember() {
        tfIdMember.setStyle("");    lblErrorIdMember.setText("");
        tfNamaMember.setStyle("");  lblErrorNamaMember.setText("");
        tfEmailMember.setStyle(""); lblErrorEmailMember.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormMember() {
        bersihkanErrorMember();
        tfIdMember.clear();
        tfNamaMember.clear();
        tfEmailMember.clear();
        chkSetujuMember.setSelected(false);
    }
}