package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import laundry.config.Koneksi;
import laundry.exception.LaundryException;
import laundry.exception.StokTidakCukupException;
import laundry.exception.TransaksiKosongException;
import laundry.model.DetailTransaksi;
import laundry.model.Transaksi;

public class TransaksiDAO {

    /**
     * Menyimpan 1 header (bagian kiloan: layanan + total berat) + banyak detail (catatan pakaian dan item satuan) dalam SATU transaksi database
     * (commit semua, atau rollback semua kalau ada yang gagal).
     *
     * Aturan bisnis yang divalidasi di sini:
     *  1. detail tidak boleh kosong        -> TransaksiKosongException
     *  2. stok pewangi harus mencukupi   -> StokTidakCukupException
     */
    public void simpan(Transaksi t) throws SQLException, LaundryException {
        if (t.getDetail().isEmpty()) {
            throw new TransaksiKosongException();
        }

        // pewangi dipakai 1 sachet per transaksi
        Map<Integer, Integer> kebutuhan = new LinkedHashMap<>();
        if (t.getPewangi() != null) {
            kebutuhan.put(t.getPewangi().getId(), 1);
        }

        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                // --- cek stok (baris dikunci supaya aman kalau ada 2 kasir sekaligus) ---
                for (Map.Entry<Integer, Integer> e : kebutuhan.entrySet()) {
                    String cek = "SELECT nama, stok FROM pewangi WHERE id_pewangi = ? FOR UPDATE";
                    try (PreparedStatement ps = c.prepareStatement(cek)) {
                        ps.setInt(1, e.getKey());
                        try (ResultSet rs = ps.executeQuery()) {
                            if (!rs.next()) {
                                throw new LaundryException("Pewangi yang dipilih sudah tidak ada.");
                            }
                            int stok = rs.getInt("stok");
                            if (stok < e.getValue()) {
                                throw new StokTidakCukupException(rs.getString("nama"), stok, e.getValue());
                            }
                        }
                    }
                }

                // --- simpan header ---
                LocalDateTime sekarang = LocalDateTime.now();
                String noNota = "LDR-" + sekarang.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
                String sqlHeader = "INSERT INTO transaksi (no_nota, tanggal, id_pelanggan, id_user, id_layanan, id_pewangi, jumlah, total_bayar) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                int idTransaksi;
                try (PreparedStatement ps = c.prepareStatement(sqlHeader, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, noNota);
                    ps.setTimestamp(2, Timestamp.valueOf(sekarang));
                    ps.setInt(3, t.getPelanggan().getId());
                    ps.setInt(4, t.getPetugas().getId());
                    if (t.getLayananKiloan() == null) {
                        ps.setNull(5, Types.INTEGER);
                    } else {
                        ps.setInt(5, t.getLayananKiloan().getId());
                    }
                    if (t.getPewangi() == null) {
                        ps.setNull(6, Types.INTEGER);
                    } else {
                        ps.setInt(6, t.getPewangi().getId());
                    }
                    ps.setDouble(7, t.getBeratKg());
                    ps.setDouble(8, t.getTotal());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idTransaksi = keys.getInt(1);
                    }
                }

                // --- simpan detail: catatan pakaian kiloan (Rp0) dan item satuan (berharga) ---
                String sqlDetail = "INSERT INTO detail_transaksi "
                        + "(id_transaksi, id_layanan, jenis_pakaian, jumlah_pcs, subtotal) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement ps = c.prepareStatement(sqlDetail)) {
                    for (DetailTransaksi d : t.getDetail()) {
                        ps.setInt(1, idTransaksi);
                        if (d.isSatuan()) {
                            ps.setInt(2, d.getLayananSatuan().getId());
                        } else {
                            ps.setNull(2, Types.INTEGER);
                        }
                        ps.setString(3, d.getNama());
                        ps.setInt(4, d.getJumlahPcs());
                        ps.setDouble(5, d.getSubtotal());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // --- kurangi stok pewangi ---
                try (PreparedStatement ps = c.prepareStatement(
                        "UPDATE pewangi SET stok = stok - ? WHERE id_pewangi = ?")) {
                    for (Map.Entry<Integer, Integer> e : kebutuhan.entrySet()) {
                        ps.setInt(1, e.getValue());
                        ps.setInt(2, e.getKey());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                c.commit();
                t.setId(idTransaksi);
                t.setNoNota(noNota);
                t.setTanggal(sekarang);
            } catch (SQLException | LaundryException | RuntimeException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }
}
