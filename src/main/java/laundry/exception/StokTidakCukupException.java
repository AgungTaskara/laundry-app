package laundry.exception;

/** ATURAN BISNIS 1: pewangi yang dipakai di transaksi harus punya stok yang cukup. */
public class StokTidakCukupException extends LaundryException {

    private final String namaPewangi;
    private final int stokTersedia;
    private final int dibutuhkan;

    public StokTidakCukupException(String namaPewangi, int stokTersedia, int dibutuhkan) {
        super("Stok pewangi \"" + namaPewangi + "\" tidak cukup. Tersedia: "
                + stokTersedia + ", dibutuhkan: " + dibutuhkan + ".");
        this.namaPewangi = namaPewangi;
        this.stokTersedia = stokTersedia;
        this.dibutuhkan = dibutuhkan;
    }

    public String getNamaPewangi() { return namaPewangi; }
    public int getStokTersedia() { return stokTersedia; }
    public int getDibutuhkan() { return dibutuhkan; }
}
