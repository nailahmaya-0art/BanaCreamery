package com.mycompany.banacreamery.model;

import java.io.Serializable;
import java.time.LocalDate;

// Kelas induk abstrak seluruh varian produk es krim dengan enkapsulasi atribut dan validasi dasar
public abstract class ProdukEsKrim implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kodeProduk;
    private String namaVarian;
    private double hargaDasar;
    private int stok;

    protected String kategoriRasa = "Signature";
    protected LocalDate tanggalProduksi = LocalDate.now();
    protected String deskripsi = "-";
    protected boolean tersedia = true;

    public static int totalProdukBerhasilDibuat = 0;

    // Menginisialisasi atribut dasar produk dan memastikan harga serta stok tidak negatif
    public ProdukEsKrim(String kodeProduk, String namaVarian, double hargaDasar, int stok) throws Exception {
        if (hargaDasar < 0) {
            throw new Exception("Harga dasar tidak boleh bernilai negatif!");
        }
        if (stok < 0) {
            throw new Exception("Jumlah stok tidak boleh bernilai negatif!");
        }
        this.kodeProduk = kodeProduk;
        this.namaVarian = namaVarian;
        this.hargaDasar = hargaDasar;
        this.stok = stok;
        totalProdukBerhasilDibuat++;
    }

    // Getter dan setter dengan proteksi nilai non-negatif pada harga dan stok
    public String getKodeProduk() { return kodeProduk; }
    public String getNamaVarian() { return namaVarian; }
    public double getHargaDasar() { return hargaDasar; }
    public int getStok() { return stok; }

    public void setHargaDasar(double hargaDasar) {
        this.hargaDasar = (hargaDasar < 0) ? 0 : hargaDasar;
    }

    public void setStok(int stok) {
        this.stok = (stok < 0) ? 0 : stok;
    }

    public String getKategoriRasa() { return (kategoriRasa == null) ? "Signature" : kategoriRasa; }
    public void setKategoriRasa(String kategoriRasa) { this.kategoriRasa = kategoriRasa; }

    public LocalDate getTanggalProduksi() { return tanggalProduksi; }
    public void setTanggalProduksi(LocalDate tanggalProduksi) { this.tanggalProduksi = tanggalProduksi; }

    public String getDeskripsi() { return (deskripsi == null || deskripsi.isBlank()) ? "-" : deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public boolean isTersedia() { return tersedia; }
    public void setTersedia(boolean tersedia) { this.tersedia = tersedia; }

    // Menghitung harga jual standar (dapat di-override oleh masing-masing subkelas)
    public double hitungHargaJual() {
        return hargaDasar;
    }

    public void caraPenyajian() {
        System.out.println("-> Cara Penyajian: Disajikan dalam wadah standar.");
    }
    
    public String getInfoTeks() {
        return String.format("[%s] %s | Harga: Rp%.2f | Stok: %d",
                kodeProduk, namaVarian, hitungHargaJual(), stok);
    }

    // Menyusun informasi detail lengkap produk untuk ditampilkan pada dialog detail GUI
    public String getDetailLengkap() {
        String tgl = (tanggalProduksi != null) ? tanggalProduksi.toString() : "-";
        String status = tersedia ? "Tersedia di Etalase" : "Tidak Tersedia / Cadangan";
        return getInfoTeks()
                + "\nKategori Rasa    : " + getKategoriRasa()
                + "\nTanggal Produksi : " + tgl
                + "\nStatus Etalase   : " + status
                + "\nCatatan Varian   : " + getDeskripsi();
    }

    public abstract void tampilkanInfo();
    public abstract void hitungDiskonKadaluarsa();
}