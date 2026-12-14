package com.mycompany.banacreamery.test;

import com.mycompany.banacreamery.model.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Pengujian terisolasi (Unit & Integration Test) untuk lapisan Model BanaCreamery
 * tanpa membuka antarmuka grafis JavaFX.
 *
 * @author Nailah Maya
 * @version 2.0
 */
public class ModelTest {

    // Menjalankan seluruh skenario uji unit dan integrasi Model dengan pernyataan assert (-ea)
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST BANACREAMERY ===");

        // TC-01 (Positive): Pembuatan objek Gelato valid
        try {
            Gelato g1 = new Gelato("GEL10", "Hazelnut Rocher", 32000, 15, 4.5, "Milk-Based");
            assert "Hazelnut Rocher".equals(g1.getNamaVarian()) : "Nama varian tidak sesuai";
            assert Math.abs(g1.hitungHargaJual() - 36800.0) < 0.01 : "Perhitungan harga jual Gelato keliru";
            System.out.println("[PASS] TC-01: Pembuatan objek Gelato & kalkulasi harga valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak persentase lemak negatif pada Gelato
        try {
            new Gelato("GEL11", "Gelato Negatif", 25000, 10, -2.5, "Milk-Based");
            System.out.println("[FAIL] TC-02: Seharusnya melempar Exception karena lemak negatif.");
        } catch (Exception e) {
            System.out.println("[PASS] TC-02: Validasi persentase lemak negatif berhasil ditolak -> " + e.getMessage());
        }

        // TC-03 (Negative): Menolak jumlah scoop <= 0 pada Sundae
        try {
            new Sundae("SUN10", "Sundae Kosong", 20000, 5, "Oreo", 0);
            System.out.println("[FAIL] TC-03: Seharusnya melempar Exception karena scoop <= 0.");
        } catch (Exception e) {
            System.out.println("[PASS] TC-03: Validasi jumlah scoop Sundae berhasil ditolak -> " + e.getMessage());
        }

        // TC-04 (Negative & Encapsulation): Daftar produk read-only (unmodifiableList)
        try {
            TokoBanaCreamery model = new TokoBanaCreamery("Uji Enkapsulasi", "test_db.dat", "test_log.txt");
            model.tambahProduk(new Sundae("SUN11", "Caramel Sundae", 24000, 8, "Almond", 2));
            assert model.getJumlahProduk() == 1 : "Jumlah produk seharusnya 1";

            List<ProdukEsKrim> readOnly = model.getDaftarProduk();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahProduk valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative): Penolakan duplikasi Kode Produk & ID Member di Model
        try {
            TokoBanaCreamery model = new TokoBanaCreamery("Uji Duplikasi", "test_db.dat", "test_log.txt");
            model.tambahProduk(new EsKrimPop("POP10", "Matcha Pop", 18000, 12, "Bambu", true));
            model.tambahProduk(new EsKrimPop("POP10", "Matcha Duplikat", 18000, 12, "Bambu", true));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi kode produk.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi kode produk ditolak oleh Model -> " + e.getMessage());
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-05: " + e.getMessage());
        }

        // TC-06 (Integration): Persistensi File I/O (.dat & log transaksi .txt)
        String fileDbUji = "test_banacreamery.dat";
        String fileLogUji = "test_log_bana.txt";
        try {
            TokoBanaCreamery modelSimpan = new TokoBanaCreamery("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahProduk(new Gelato("GEL99", "Uji Persistensi", 28000, 10, 4.0, "Milk-Based"));
            modelSimpan.tambahMember(new Member("MEM099", "Tester PBO", "tester@email.com"));
            modelSimpan.prosesPemesanan("MEM099", 0, 2, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            TokoBanaCreamery modelMuat = new TokoBanaCreamery("Uji I/O", fileDbUji, fileLogUji);
            modelMuat.muatDataDariFile();

            ProdukEsKrim ditemukan = modelMuat.cariProdukObjek("Uji Persistensi");
            assert ditemukan != null && ditemukan.getStok() == 8 : "Stok gagal tersimpan atau dimuat ulang";
            assert modelMuat.getJumlahMember() == 1 : "Member gagal dimuat ulang";
            assert modelMuat.bacaLogTransaksiTeks().contains("MEM099") : "Log transaksi tidak tercatat";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            // Membersihkan berkas sementara hasil pengujian agar tidak mengotori direktori proyek
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}