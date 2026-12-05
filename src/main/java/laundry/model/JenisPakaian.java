package laundry.model;

/** Jenis barang yang dicuci. Dipilih per baris detail transaksi. */
public enum JenisPakaian {
    BAJU("Baju"),
    KAOS("Kaos"),
    KEMEJA("Kemeja"),
    CELANA("Celana"),
    JAKET("Jaket"),
    SWEATER("Sweater"),
    JAS("Jas"),
    ROK_GAUN("Rok / Gaun"),
    SERAGAM("Seragam"),
    HANDUK("Handuk"),
    SELIMUT("Selimut"),
    SEPRAI("Seprai"),
    BEDCOVER("Bedcover"),
    LAINNYA("Lainnya");

    private final String label;

    JenisPakaian(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    /** Dipakai untuk menyimpan ke database (kolom jenis_pakaian). */
    public static JenisPakaian dariLabel(String label) {
        for (JenisPakaian j : values()) {
            if (j.label.equalsIgnoreCase(label)) {
                return j;
            }
        }
        return LAINNYA;
    }

    @Override
    public String toString() { return label; }
}
