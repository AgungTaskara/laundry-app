package laundry.model;

/** Subclass 1: harga per kg, diskon 10% bila cucian minimal 10 kg. */
public class LayananKiloan extends Layanan {

    private static final double BATAS_DISKON_KG = 10;
    private static final double DISKON = 0.10;
    private static final double MINIMAL_KG = 1;   // berat di bawah 1 kg ditagih 1 kg

    public LayananKiloan(int id, String nama, double hargaDasar) {
        super(id, nama, hargaDasar);
    }

    @Override
    public String getJenis() { return "KILOAN"; }

    @Override
    public String getSatuan() { return "kg"; }

    @Override
    public double hitungHarga(double jumlah) {
        jumlah = Math.max(jumlah, MINIMAL_KG);
        double total = getHargaDasar() * jumlah;
        if (jumlah >= BATAS_DISKON_KG) {
            total = total * (1 - DISKON);
        }
        return total;
    }

    @Override
    public String getKeterangan() {
        return "Harga x kg (min. 1 kg), diskon 10% jika >= 10 kg";
    }
}
