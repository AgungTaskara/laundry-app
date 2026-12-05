package laundry.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * HEADER transaksi. Satu transaksi bisa berisi:
 *  - bagian KILOAN : satu layanan kiloan/express + total berat (kg) untuk SEMUA pakaian campur
 *  - bagian SATUAN : barang yang dihitung per pcs (bedcover, jas, ...)
 * DetailTransaksi menyimpan rincian pakaian kiloan (catatan, Rp0) dan item satuan (berharga).
 */
public class Transaksi {

    private int id;
    private String noNota;
    private LocalDateTime tanggal;
    private final Pelanggan pelanggan;
    private final User petugas;
    private final Layanan layananKiloan;   // null jika tidak ada cucian kiloan
    private final double beratKg;          // 0 jika tidak ada cucian kiloan
    private final Pewangi pewangi;         // boleh null (hanya untuk bagian kiloan)
    private final List<DetailTransaksi> detail = new ArrayList<>();

    public Transaksi(Pelanggan pelanggan, User petugas, Layanan layananKiloan, double beratKg, Pewangi pewangi) {
        if (beratKg < 0) {
            throw new IllegalArgumentException("Berat tidak boleh negatif.");
        }
        boolean adaKiloan = layananKiloan != null && beratKg > 0;
        this.pelanggan = pelanggan;
        this.petugas = petugas;
        this.layananKiloan = adaKiloan ? layananKiloan : null;
        this.beratKg = adaKiloan ? beratKg : 0;
        this.pewangi = adaKiloan ? pewangi : null;
    }

    public void tambahDetail(DetailTransaksi d) {
        detail.add(d);
    }

    public boolean adaKiloan() {
        return layananKiloan != null;
    }

    /** Harga bagian kiloan: hanya dari total berat, tidak ikut rincian pakaian. */
    public double getHargaKiloan() {
        return layananKiloan == null ? 0 : layananKiloan.hitungHarga(beratKg);
    }

    /** Jumlah harga semua item satuan. */
    public double getHargaSatuan() {
        double total = 0;
        for (DetailTransaksi d : detail) {
            total += d.getSubtotal();
        }
        return total;
    }

    public double getTotal() {
        return getHargaKiloan() + getHargaSatuan();
    }

    public int getId() { return id; }
    public String getNoNota() { return noNota; }
    public LocalDateTime getTanggal() { return tanggal; }
    public Pelanggan getPelanggan() { return pelanggan; }
    public User getPetugas() { return petugas; }
    public Layanan getLayananKiloan() { return layananKiloan; }
    public double getBeratKg() { return beratKg; }
    public Pewangi getPewangi() { return pewangi; }
    public List<DetailTransaksi> getDetail() { return detail; }

    public void setId(int id) { this.id = id; }
    public void setNoNota(String noNota) { this.noNota = noNota; }
    public void setTanggal(LocalDateTime tanggal) { this.tanggal = tanggal; }
}
