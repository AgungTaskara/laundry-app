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
import laundry.model.Pewangi;

public class PewangiDAO implements Crudable<Pewangi> {

    @Override
    public void tambah(Pewangi p) throws SQLException {
        String sql = "INSERT INTO pewangi (nama, stok) VALUES (?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setInt(2, p.getStok());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pewangi p) throws SQLException {
        String sql = "UPDATE pewangi SET nama = ?, stok = ? WHERE id_pewangi = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setInt(2, p.getStok());
            ps.setInt(3, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Pewangi p) throws SQLException, LaundryException {
        int dipakai = Koneksi.hitung("SELECT COUNT(*) FROM transaksi WHERE id_pewangi = ?", p.getId());
        if (dipakai > 0) {
            throw new DataTerpakaiException("Pewangi \"" + p.getNama() + "\"", dipakai);
        }
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pewangi WHERE id_pewangi = ?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pewangi> cari(String kataKunci) throws SQLException {
        String sql = "SELECT id_pewangi, nama, stok FROM pewangi WHERE nama LIKE ? ORDER BY nama";
        List<Pewangi> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kataKunci + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pewangi(rs.getInt("id_pewangi"), rs.getString("nama"), rs.getInt("stok")));
                }
            }
        }
        return hasil;
    }
}
