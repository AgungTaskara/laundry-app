package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import laundry.config.Koneksi;
import laundry.exception.DataTerpakaiException;
import laundry.exception.LaundryException;
import laundry.model.Layanan;
import laundry.model.LayananFactory;

public class LayananDAO implements Crudable<Layanan> {

    @Override
    public void tambah(Layanan l) throws SQLException {
        String sql = "INSERT INTO layanan (nama, jenis, harga_dasar) VALUES (?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getNama());
            ps.setString(2, l.getJenis());
            ps.setDouble(3, l.getHargaDasar());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Layanan l) throws SQLException {
        String sql = "UPDATE layanan SET nama = ?, jenis = ?, harga_dasar = ? WHERE id_layanan = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, l.getNama());
            ps.setString(2, l.getJenis());
            ps.setDouble(3, l.getHargaDasar());
            ps.setInt(4, l.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Layanan l) throws SQLException, LaundryException {
        int dipakai = Koneksi.hitung("SELECT COUNT(*) FROM transaksi WHERE id_layanan = ?", l.getId())
                + Koneksi.hitung("SELECT COUNT(*) FROM detail_transaksi WHERE id_layanan = ?", l.getId());
        if (dipakai > 0) {
            throw new DataTerpakaiException("Layanan \"" + l.getNama() + "\"", dipakai);
        }
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM layanan WHERE id_layanan = ?")) {
            ps.setInt(1, l.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Layanan> cari(String kataKunci) throws SQLException {
        String sql = "SELECT id_layanan, nama, jenis, harga_dasar FROM layanan "
                + "WHERE nama LIKE ? OR jenis LIKE ? ORDER BY nama";
        String pola = "%" + kataKunci + "%";
        List<Layanan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Factory memilih subclass (Kiloan / Satuan / Express) dari kolom jenis
                    hasil.add(LayananFactory.buat(rs.getInt("id_layanan"), rs.getString("nama"),
                            rs.getDouble("harga_dasar"), rs.getString("jenis")));
                }
            }
        }
        return hasil;
    }
}
