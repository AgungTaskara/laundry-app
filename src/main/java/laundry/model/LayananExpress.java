package laundry.model;

/** Subclass 3: layanan kilat (selesai di hari yang sama), tarif 1,5x harga dasar. */
public class LayananExpress extends Layanan {

    private static final double FAKTOR_EXPRESS = 1.5;
    private static final double MINIMAL_KG = 1;   // berat di bawah 1 kg ditagih 1 kg

    public LayananExpress(int id, String nama, double hargaDasar) {
        super(id, nama, hargaDasar);
    }

    @Override
    public String getJenis() { return "EXPRESS"; }

    @Override
    public String getSatuan() { return "kg"; }

    @Override
    public double hitungHarga(double jumlah) {
        return getHargaDasar() * Math.max(jumlah, MINIMAL_KG) * FAKTOR_EXPRESS;
    }

    @Override
    public String getKeterangan() {
        return "Harga x kg (min. 1 kg) x 1,5 (biaya kilat)";
    }
}
