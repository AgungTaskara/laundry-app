package laundry.model;

/**
 * HIERARKI CLASS - induk (abstract class).
 * Tiga subclass: LayananKiloan, LayananSatuan, LayananExpress.
 * Masing-masing menghitung harga dengan cara berbeda (hitungHarga).
 */
public abstract class Layanan {

    private int id;
    private String nama;
    private double hargaDasar;

    protected Layanan(int id, String nama, double hargaDasar) {
        this.id = id;
        this.nama = nama;
        this.hargaDasar = hargaDasar;
    }

    /** Nama jenis, sama dengan nilai kolom "jenis" di database. */
    public abstract String getJenis();

    /** Satuan jumlah: "kg" atau "pcs". */
    public abstract String getSatuan();

    /** Aturan penghitungan harga untuk jumlah tertentu - BEDA di tiap subclass. */
    public abstract double hitungHarga(double jumlah);

    /** Penjelasan singkat cara hitung (ditampilkan di tabel master). */
    public abstract String getKeterangan();

    public int getId() { return id; }
    public String getNama() { return nama; }
    public double getHargaDasar() { return hargaDasar; }

    public void setId(int id) { this.id = id; }
    public void setNama(String nama) { this.nama = nama; }
    public void setHargaDasar(double hargaDasar) { this.hargaDasar = hargaDasar; }

    @Override
    public String toString() {
        return nama + " [" + getJenis() + "]";
    }
}
