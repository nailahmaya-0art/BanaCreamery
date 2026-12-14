package com.mycompany.banacreamery.model;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * Mengelola inventaris {@link ProdukEsKrim}, keanggotaan {@link Member}, aturan bisnis,
 * transaksi pemesanan, serta penyimpanan data persisten berbasis File I/O.
 *
 * @author Nailah Maya
 * @version 2.0
 */
public class TokoBanaCreamery {

    // Konstanta nama berkas database biner, berkas log teks, dan panjang minimal nama toko
    private static final String DEFAULT_FILE_DATABASE = "data_banacreamery.dat";
    private static final String DEFAULT_FILE_LOG = "log_transaksi.txt";
    private static final int PANJANG_MINIMAL_NAMA_TOKO = 3;

    private String namaToko;
    private final String fileDatabase;
    private final String fileLog;
    private DapurProduksi dapurUtama;
    private ArrayList<ProdukEsKrim> inventory;
    private HashMap<String, Member> dataMember;

    public TokoBanaCreamery(String namaToko) {
        this(namaToko, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    // Menginisialisasi struktur data inventaris, daftar member, dan komponen dapur produksi
    public TokoBanaCreamery(String namaToko, String fileDatabase, String fileLog) {
        this.namaToko = namaToko;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.dapurUtama = new DapurProduksi("Dapur Utama Artisan", 500);
        this.inventory = new ArrayList<>();
        this.dataMember = new HashMap<>();
    }

    public void bukaToko() {
        System.out.println("\nMenginisialisasi Sistem " + this.namaToko);
        dapurUtama.statusDapur();
    }

    /**
     * Menambahkan varian produk es krim baru ke dalam inventaris setelah memvalidasi
     * objek dan keunikan kode produk.
     *
     * @param p objek {@link ProdukEsKrim} yang akan ditambahkan
     * @throws IllegalArgumentException jika objek null atau kode produk sudah terdaftar
     */
    public void tambahProduk(ProdukEsKrim p) {
        if (p == null) {
            throw new IllegalArgumentException("Objek produk tidak boleh null.");
        }
        if (isKodeProdukTerdaftar(p.getKodeProduk())) {
            throw new IllegalArgumentException("Kode produk " + p.getKodeProduk() + " sudah terdaftar.");
        }
        inventory.add(p);
        System.out.println("   [✓] Produk berhasil ditambahkan. (Total Inventory: " + inventory.size() + ")");
    }

    // Menampilkan seluruh inventaris produk beserta info polimorfik interface ke konsol
    public void lihatSemuaProduk() {
        if (inventory.isEmpty()) {
            System.out.println("   Belum ada produk tersimpan.");
            return;
        }
        cetakHeaderTabel();
        for (int i = 0; i < inventory.size(); i++) {
            System.out.printf("| %-3d ", (i + 1));
            inventory.get(i).tampilkanInfo();

            inventory.get(i).hitungDiskonKadaluarsa();

            if (inventory.get(i) instanceof DapatDipesan itemBisaDipesan) {
                itemBisaDipesan.prosesPemesananKhusus();
            }

            if (inventory.get(i) instanceof DapatDinilai itemBisaDinilai) {
                itemBisaDinilai.beriRating(5);
            }
            System.out.println("-".repeat(120));
        }
    }

    public void cariProduk(String nama) throws ProdukTidakDitemukanException {
        boolean ditemukan = false;
        System.out.println("\nHasil Pencarian Varian: \"" + nama + "\"");
        for (ProdukEsKrim p : inventory) {
            if (p.getNamaVarian().equalsIgnoreCase(nama) || p.getNamaVarian().toLowerCase().contains(nama.toLowerCase())) {
                p.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new ProdukTidakDitemukanException("   [!] Produk dengan nama varian tersebut tidak ditemukan.");
        }
    }

    /**
     * Mendaftarkan member baru ke sistem setelah memastikan ID member belum terdaftar.
     *
     * @param m objek {@link Member} yang akan didaftarkan
     * @throws IllegalArgumentException jika objek null atau ID member duplikat
     */
    public void tambahMember(Member m) {
        if (m == null) {
            throw new IllegalArgumentException("Objek member tidak boleh null.");
        }
        String idNormalized = m.getIdMember().trim().toUpperCase();
        if (dataMember.containsKey(idNormalized)) {
            throw new IllegalArgumentException("ID Member " + idNormalized + " sudah terdaftar (duplikasi ditolak).");
        }
        dataMember.put(idNormalized, m);
        System.out.println("   [✓] Member " + m.getNamaMember() + " berhasil terdaftar!");
    }

    public void cariMember(String id) {
        if (dataMember.containsKey(id)) {
            System.out.println("   Ditemukan! Nama Member: " + dataMember.get(id).getNamaMember());
        } else {
            System.out.println("   Member dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaMember() {
        System.out.println("Total Member Terdaftar: " + dataMember.size());
        for (Member m : dataMember.values()) {
            System.out.println("- ID: " + m.getIdMember() + " | Nama: " + m.getNamaMember());
        }
    }

    /**
     * Menyimpan seluruh daftar produk dan data member ke berkas serialisasi (.dat).
     *
     * @throws IOException jika terjadi kegagalan saat menulis ke berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            out.writeObject(this.inventory);
            out.writeObject(this.dataMember);
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk!");
        }
    }

    /**
     * Memuat kembali daftar produk dan data member dari berkas serialisasi (.dat).
     *
     * @throws IOException            jika terjadi kegagalan saat membaca berkas
     * @throws ClassNotFoundException jika definisi kelas serialisasi tidak ditemukan
     */
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File file = new File(fileDatabase);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            this.inventory = (ArrayList<ProdukEsKrim>) in.readObject();
            this.dataMember = (HashMap<String, Member>) in.readObject();
            ProdukEsKrim.totalProdukBerhasilDibuat = this.inventory.size();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan.");
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\nRIWAYAT LOG TRANSAKSI BANACREAMERY");
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            System.out.println("   Belum ada log transaksi tersimpan.");
            return;
        }

        try (Scanner reader = new Scanner(berkasLog)) {
            while (reader.hasNextLine()) {
                System.out.println(reader.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("   [!] Gagal membuka file log: " + e.getMessage());
        }
    }

    // Getter data tunggal dan ringkasan statistik inventaris
    public Member getMember(String id) {
        if (id == null) return null;
        return dataMember.get(id.trim().toUpperCase());
    }

    public ProdukEsKrim getProduk(int index) {
        if (index < 0 || index >= inventory.size()) {
            throw new IndexOutOfBoundsException("Indeks produk tidak valid.");
        }
        return inventory.get(index);
    }

    public int getJumlahProduk() {
        return inventory.size();
    }

    public String getNamaToko() {
        return this.namaToko;
    }

    public int getJumlahMember() {
        return this.dataMember.size();
    }

    public String getSemuaProdukTeks() {
        if (inventory.isEmpty()) {
            return "Belum ada produk tersimpan di BanaCreamery.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < inventory.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(inventory.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariProdukLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaProdukTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (ProdukEsKrim p : inventory) {
            if (p.getNamaVarian().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(p.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada varian produk yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    private static void cetakHeaderTabel() {
        System.out.println("=".repeat(120));
        System.out.printf("| %-3s | %-6s | %-18s | %-11s | %-4s | %-14s | %-38s |%n",
                "No", "Kode", "Nama Varian", "Harga Jual", "Stok", "Kategori", "Spesifikasi Tambahan");
        System.out.println("=".repeat(120));
    }

    // Validasi nama toko serta pengecekan keunikan kode produk dan ID member
    public void setNamaToko(String namaToko) {
        if (namaToko == null || namaToko.trim().length() < PANJANG_MINIMAL_NAMA_TOKO) {
            throw new IllegalArgumentException(
                    "Nama toko minimal " + PANJANG_MINIMAL_NAMA_TOKO + " karakter.");
        }
        this.namaToko = namaToko.trim();
    }

    public boolean isKodeProdukTerdaftar(String kode) {
        if (kode == null) return false;
        for (ProdukEsKrim p : inventory) {
            if (p.getKodeProduk().equalsIgnoreCase(kode.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean isIdMemberTerdaftar(String id) {
        if (id == null) return false;
        return dataMember.containsKey(id.trim().toUpperCase());
    }

    // Mengembalikan tampilan koleksi read-only untuk menjaga enkapsulasi Model
    public List<ProdukEsKrim> getDaftarProduk() {
        return Collections.unmodifiableList(this.inventory);
    }

    public List<Member> getDaftarMember() {
        return Collections.unmodifiableList(new ArrayList<>(this.dataMember.values()));
    }

    // Operasi penghapusan, pembaruan stok, dan pencarian objek produk
    public void hapusProduk(int index) {
        if (index < 0 || index >= inventory.size()) {
            throw new IndexOutOfBoundsException("Indeks produk tidak valid.");
        }
        inventory.remove(index);
        ProdukEsKrim.totalProdukBerhasilDibuat = inventory.size();
    }

    public void updateStokProduk(int index, int perubahanStok) {
        ProdukEsKrim target = getProduk(index);
        int stokBaru = target.getStok() + perubahanStok;
        if (stokBaru < 0) {
            throw new IllegalArgumentException("Stok tidak boleh bernilai negatif (" + stokBaru + ").");
        }
        target.setStok(stokBaru);
    }

    public ProdukEsKrim cariProdukObjek(String nama) throws ProdukTidakDitemukanException {
        if (nama == null || nama.isBlank()) {
            throw new ProdukTidakDitemukanException("Nama varian pencarian tidak boleh kosong.");
        }
        for (ProdukEsKrim p : inventory) {
            if (p.getNamaVarian().equalsIgnoreCase(nama.trim())) {
                return p;
            }
        }
        throw new ProdukTidakDitemukanException("Varian '" + nama + "' tidak ditemukan di inventaris.");
    }

    /**
     * Memvalidasi aturan bisnis pemesanan es krim, mengurangi stok, dan mencatat log transaksi.
     *
     * @param idMember      ID member terdaftar
     * @param indexProduk   indeks produk yang dipesan
     * @param jumlahPorsi   jumlah porsi yang dipesan
     * @param tanggalPesan  tanggal transaksi pemesanan
     * @return ringkasan struk pemesanan untuk ditampilkan pada antarmuka
     * @throws IOException              jika gagal menulis log ke berkas teks
     * @throws IllegalArgumentException jika member tidak ditemukan atau parameter tidak valid
     * @throws IllegalStateException    jika produk tidak tersedia atau stok tidak mencukupi
     */
    public String prosesPemesanan(String idMember, int indexProduk, int jumlahPorsi, LocalDate tanggalPesan) throws IOException {
        if (idMember == null || idMember.isBlank() || tanggalPesan == null) {
            throw new IllegalArgumentException("ID Member dan tanggal pemesanan wajib diisi.");
        }
        if (jumlahPorsi <= 0) {
            throw new IllegalArgumentException("Jumlah porsi harus lebih dari 0.");
        }
        Member pembeli = getMember(idMember);
        if (pembeli == null) {
            throw new IllegalArgumentException(
                    "ID Member \"" + idMember + "\" belum terdaftar. Daftarkan di tab Manajemen Member terlebih dahulu.");
        }
        ProdukEsKrim item = getProduk(indexProduk);
        if (!item.isTersedia()) {
            throw new IllegalStateException(
                    "Varian \"" + item.getNamaVarian() + "\" berstatus tidak tersedia di etalase.");
        }
        if (item.getStok() < jumlahPorsi) {
            throw new IllegalStateException(
                    "Stok \"" + item.getNamaVarian() + "\" tidak mencukupi (tersisa " + item.getStok() + " porsi).");
        }

        // Mengurangi stok produk dan menghitung total pembayaran
        item.setStok(item.getStok() - jumlahPorsi);
        double totalHarga = item.hitungHargaJual() * jumlahPorsi;

        StringBuilder struk = new StringBuilder();
        struk.append("Member  : ").append(pembeli.getNamaMember()).append(" (").append(pembeli.getIdMember()).append(")\n");
        struk.append("Varian  : ").append(item.getNamaVarian()).append("\n");
        struk.append("Porsi   : ").append(jumlahPorsi).append(" porsi\n");
        struk.append("Tanggal : ").append(tanggalPesan).append("\n");
        struk.append("Total   : Rp ").append(String.format("%.2f", totalHarga)).append("\n");
        struk.append("Status  : Transaksi berhasil dicatat.");

        // Mencatat riwayat transaksi ke berkas teks menggunakan try-with-resources
        try (FileWriter pipaTulis = new FileWriter(fileLog, true)) {
            String log = String.format("[%s] Member: %s [%s] | Produk: %s [%s] | Porsi: %d | Total: Rp%.2f%n",
                    tanggalPesan, pembeli.getNamaMember(), pembeli.getIdMember(),
                    item.getNamaVarian(), item.getKodeProduk(), jumlahPorsi, totalHarga);
            pipaTulis.write(log);
        }
        return struk.toString();
    }

    // Membaca seluruh isi berkas log_transaksi.txt untuk ditampilkan ke antarmuka
    public String bacaLogTransaksiTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada catatan transaksi pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(berkasLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}