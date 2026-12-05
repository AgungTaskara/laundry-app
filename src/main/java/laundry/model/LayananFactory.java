package laundry.model;

/** Membuat subclass Layanan yang tepat berdasarkan kolom "jenis" dari database / form. */
public final class LayananFactory {

    public static final String[] DAFTAR_JENIS = {"KILOAN", "SATUAN", "EXPRESS"};

    private LayananFactory() { }

    public static Layanan buat(int id, String nama, double hargaDasar, String jenis) {
        switch (jenis) {
            case "KILOAN":
                return new LayananKiloan(id, nama, hargaDasar);
            case "SATUAN":
                return new LayananSatuan(id, nama, hargaDasar);
            case "EXPRESS":
                return new LayananExpress(id, nama, hargaDasar);
            default:
                throw new IllegalArgumentException("Jenis layanan tidak dikenal: " + jenis);
        }
    }
}
