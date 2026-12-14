package com.mycompany.banacreamery.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

// Kelas utilitas pemrosesan transaksi pemesanan dan pencatatan riwayat ke berkas log teks
public class TransaksiPemesanan {

    // Helper untuk meratakan teks judul struk di tengah lebar kolom konsol
    private static String centerText(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }

    // Memproses transaksi versi konsol dan mencatatnya ke log_transaksi.txt
    public static void prosesTransaksi(Member member, ProdukEsKrim produk, int porsi) {
        int width = 100;
        System.out.println("\n" + "=".repeat(width));
        System.out.println(centerText("STRUK TRANSAKSI BANACREAMERY", width));
        System.out.println("=".repeat(width));
        System.out.println(" Pembeli (Member) : " + member.getNamaMember() + " [" + member.getIdMember() + "]");
        System.out.println(" Varian Dipilih   : " + produk.getNamaVarian() + " [" + produk.getKodeProduk() + "]");
        
        produk.caraPenyajian();
        
        double total = produk.hitungHargaJual() * porsi;
        System.out.printf(" Jumlah Porsi     : %d porsi%n", porsi);
        System.out.printf(" Total Harga      : Rp%.2f%n", total);
        System.out.println(" Status Transaksi : BERHASIL DICATAT DI SISTEM");
        System.out.println("=".repeat(width));

        try (FileWriter writer = new FileWriter("log_transaksi.txt", true)) {
            String log = String.format("Member: %s [%s] | Produk: %s [%s] | Porsi: %d | Total: Rp%.2f%n",
                    member.getNamaMember(), member.getIdMember(),
                    produk.getNamaVarian(), produk.getKodeProduk(),
                    porsi, total);
            writer.write(log);
        } catch (IOException e) {
            System.out.println("   [!] Gagal menulis log transaksi: " + e.getMessage());
        }
    }

    // Memvalidasi stok, mengurangi stok produk, menulis log teks, dan mengembalikan string struk GUI
    public static String prosesTransaksiGUI(Member member, ProdukEsKrim produk, int porsi, LocalDate tanggal) throws Exception {
        if (porsi <= 0) {
            throw new IllegalArgumentException("Jumlah porsi minimal 1.");
        }
        if (produk.getStok() < porsi) {
            throw new IllegalArgumentException("Stok tidak mencukupi! Sisa stok: " + produk.getStok());
        }

        produk.setStok(produk.getStok() - porsi);
        double totalBayar = produk.hitungHargaJual() * porsi;

        StringBuilder struk = new StringBuilder();
        struk.append("Member   : ").append(member.getNamaMember()).append(" (").append(member.getIdMember()).append(")\n");
        struk.append("Varian   : ").append(produk.getNamaVarian()).append("\n");
        struk.append("Porsi    : ").append(porsi).append(" porsi\n");
        struk.append("Tanggal  : ").append(tanggal).append("\n");
        struk.append(String.format("Total    : Rp %.2f\n", totalBayar));
        struk.append("Status   : Transaksi berhasil dicatat.");

        try (FileWriter writer = new FileWriter("log_transaksi.txt", true)) {
            String log = String.format("[%s] Member: %s [%s] | Produk: %s [%s] | Porsi: %d | Total: Rp%.2f%n",
                    tanggal, member.getNamaMember(), member.getIdMember(),
                    produk.getNamaVarian(), produk.getKodeProduk(),
                    porsi, totalBayar);
            writer.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_transaksi.txt: ").append(e.getMessage());
        }
        return struk.toString();
    }
}