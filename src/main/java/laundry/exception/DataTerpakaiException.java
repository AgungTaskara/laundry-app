package laundry.exception;

/** ATURAN BISNIS 3: master data yang sudah dipakai di transaksi tidak boleh dihapus. */
public class DataTerpakaiException extends LaundryException {

    public DataTerpakaiException(String jenisData, int jumlahPemakaian) {
        super(jenisData + " tidak dapat dihapus karena sudah dipakai di "
                + jumlahPemakaian + " baris transaksi.");
    }
}
