package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import laundry.config.Koneksi;
import laundry.exception.PeriodeTidakValidException;

/** Laporan pendapatan dengan filter periode (tanggal awal s/d tanggal akhir, inklusif). */
public class LaporanDAO {

    /** Hasil olahan laporan. */
    public static class Hasil {
        /** kolom: no nota, tanggal(Timestamp), pelanggan, petugas, total(Double) */
        public final List<Object[]> daftarTransaksi = new ArrayList<>();
        /** kolom: layanan, jenis, jumlah transaksi(Integer), total jumlah(Double), pendapatan(Double) */
        public final List<Object[]> rekapPerLayanan = new ArrayList<>();
        public int jumlahTransaksi;
        public double totalPendapatan;
    }

    public Hasil susun(LocalDate dari, LocalDate sampai) throws SQLException, PeriodeTidakValidException {
        if (dari == null || sampai == null || sampai.isBefore(dari)) {
            throw new PeriodeTidakValidException();
        }
        Timestamp awal = Timestamp.valueOf(dari.atStartOfDay());
        Timestamp akhir = Timestamp.valueOf(sampai.plusDays(1).atStartOfDay());   // eksklusif

        Hasil h = new Hasil();
        try (Connection c = Koneksi.getConnection()) {

            String sqlTrx = "SELECT t.no_nota, t.tanggal, p.nama AS pelanggan, u.nama_lengkap AS petugas, t.total_bayar "
                    + "FROM transaksi t "
                    + "JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan "
                    + "JOIN users u ON u.id_user = t.id_user "
                    + "WHERE t.tanggal >= ? AND t.tanggal < ? ORDER BY t.tanggal";
            try (PreparedStatement ps = c.prepareStatement(sqlTrx)) {
                ps.setTimestamp(1, awal);
                ps.setTimestamp(2, akhir);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        double total = rs.getDouble("total_bayar");
                        h.daftarTransaksi.add(new Object[]{
                                rs.getString("no_nota"), rs.getTimestamp("tanggal"),
                                rs.getString("pelanggan"), rs.getString("petugas"), total});
                        h.jumlahTransaksi++;
                        h.totalPendapatan += total;
                    }
                }
            }

            // bagian kiloan (header) digabung dengan item satuan (detail yang punya layanan)
            String sqlRekap = "SELECT x.nama, x.jenis, COUNT(DISTINCT x.id_transaksi) AS jml_trx, "
                    + "SUM(x.jumlah) AS total_jumlah, SUM(x.pendapatan) AS pendapatan FROM ("
                    + " SELECT l.id_layanan, l.nama, l.jenis, t.id_transaksi, t.jumlah AS jumlah, "
                    + "  t.total_bayar - COALESCE((SELECT SUM(d.subtotal) FROM detail_transaksi d "
                    + "   WHERE d.id_transaksi = t.id_transaksi), 0) AS pendapatan "
                    + " FROM transaksi t JOIN layanan l ON l.id_layanan = t.id_layanan "
                    + " WHERE t.tanggal >= ? AND t.tanggal < ? "
                    + " UNION ALL "
                    + " SELECT l.id_layanan, l.nama, l.jenis, d.id_transaksi, d.jumlah_pcs, d.subtotal "
                    + " FROM detail_transaksi d "
                    + " JOIN transaksi t ON t.id_transaksi = d.id_transaksi "
                    + " JOIN layanan l ON l.id_layanan = d.id_layanan "
                    + " WHERE d.id_layanan IS NOT NULL AND t.tanggal >= ? AND t.tanggal < ? "
                    + ") x GROUP BY x.id_layanan, x.nama, x.jenis ORDER BY pendapatan DESC";
            try (PreparedStatement ps = c.prepareStatement(sqlRekap)) {
                ps.setTimestamp(1, awal);
                ps.setTimestamp(2, akhir);
                ps.setTimestamp(3, awal);
                ps.setTimestamp(4, akhir);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        h.rekapPerLayanan.add(new Object[]{
                                rs.getString("nama"), rs.getString("jenis"), rs.getInt("jml_trx"),
                                rs.getDouble("total_jumlah"), rs.getDouble("pendapatan")});
                    }
                }
            }
        }
        return h;
    }
}
