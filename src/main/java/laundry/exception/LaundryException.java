package laundry.exception;

/** Induk semua custom exception untuk aturan bisnis aplikasi laundry. */
public class LaundryException extends Exception {

    public LaundryException(String pesan) {
        super(pesan);
    }
}
