package laundry.exception;

/** ATURAN BISNIS 2: satu transaksi wajib punya minimal satu baris detail (rincian pakaian atau item satuan). */
public class TransaksiKosongException extends LaundryException {

    public TransaksiKosongException() {
        super("Transaksi tidak dapat disimpan karena belum ada baris rincian. "
                + "Tambahkan minimal satu rincian pakaian atau satu item satuan.");
    }
}
