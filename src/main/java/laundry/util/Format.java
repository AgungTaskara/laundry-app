package laundry.util;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Format tampilan: rupiah, angka, tanggal. */
public final class Format {

    public static final DateTimeFormatter TANGGAL_JAM = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Format() { }

    /** 12500 -> "Rp 12.500" */
    public static String rupiah(double nilai) {
        return "Rp " + String.format(Locale.US, "%,.0f", nilai).replace(',', '.');
    }

    /** 2.0 -> "2", 2.5 -> "2.5" */
    public static String angka(double nilai) {
        if (nilai == Math.floor(nilai)) {
            return String.valueOf((long) nilai);
        }
        return String.format(Locale.US, "%.2f", nilai);
    }
}
