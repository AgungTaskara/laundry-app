package laundry.model;

/** Subclass 2: harga per potong/pcs (bedcover, selimut, boneka). Jumlah dibulatkan ke atas. */
public class LayananSatuan extends Layanan {

    public LayananSatuan(int id, String nama, double hargaDasar) {
        super(id, nama, hargaDasar);
    }

    @Override
    public String getJenis() { return "SATUAN"; }

    @Override
    public String getSatuan() { return "pcs"; }

    @Override
    public double hitungHarga(double jumlah) {
        return getHargaDasar() * Math.ceil(jumlah);
    }

    @Override
    public String getKeterangan() {
        return "Harga x jumlah pcs (tanpa diskon)";
    }
}
