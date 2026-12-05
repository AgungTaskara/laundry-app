package laundry.model;

/**
 * Satu baris DETAIL transaksi. Ada 2 jenis:
 *  1. CATATAN kiloan : jenis pakaian + jumlah pcs, tanpa harga (layananSatuan == null, subtotal 0)
 *  2. ITEM SATUAN    : barang yang dihitung per pcs (bedcover, jas, dll), harga dari layanan satuan
 */
public class DetailTransaksi {

    private final String nama;              // jenis pakaian, atau nama layanan satuan
    private final int jumlahPcs;
    private final Layanan layananSatuan;    // null = hanya catatan

    private DetailTransaksi(String nama, int jumlahPcs, Layanan layananSatuan) {
        if (jumlahPcs <= 0) {
            throw new IllegalArgumentException("Jumlah potong harus lebih dari 0.");
        }
        this.nama = nama;
        this.jumlahPcs = jumlahPcs;
        this.layananSatuan = layananSatuan;
    }

    /** Rincian pakaian untuk cucian kiloan campur (catatan, tanpa biaya). */
    public static DetailTransaksi catatan(JenisPakaian pakaian, int jumlahPcs) {
        JenisPakaian p = pakaian == null ? JenisPakaian.LAINNYA : pakaian;
        return new DetailTransaksi(p.getLabel(), jumlahPcs, null);
    }

    /** Barang satuan yang dihitung per pcs. */
    public static DetailTransaksi satuan(Layanan layanan, int jumlahPcs) {
        return new DetailTransaksi(layanan.getNama(), jumlahPcs, layanan);
    }

    public String getNama() { return nama; }
    public int getJumlahPcs() { return jumlahPcs; }
    public Layanan getLayananSatuan() { return layananSatuan; }
    public boolean isSatuan() { return layananSatuan != null; }

    /** 0 untuk catatan; untuk item satuan dihitung oleh subclass Layanan (polimorfisme). */
    public double getSubtotal() {
        return layananSatuan == null ? 0 : layananSatuan.hitungHarga(jumlahPcs);
    }
}
