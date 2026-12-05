package laundry.exception;

/** Dipakai laporan: tanggal akhir tidak boleh lebih awal dari tanggal awal. */
public class PeriodeTidakValidException extends LaundryException {

    public PeriodeTidakValidException() {
        super("Periode tidak valid: tanggal akhir tidak boleh sebelum tanggal awal.");
    }
}
