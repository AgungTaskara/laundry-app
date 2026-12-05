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
import laundry.model.Pelanggan;

public class PelangganDAO implements Crudable<Pelanggan> {

    @Override
    public void tambah(Pelanggan p) throws SQLException {
        String sql = "INSERT INTO pelanggan (nama, no_hp, alamat) VALUES (?, ?, ?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getAlamat());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Pelanggan p) throws SQLException {
        String sql = "UPDATE pelanggan SET nama = ?, no_hp = ?, alamat = ? WHERE id_pelanggan = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getNoHp());
            ps.setString(3, p.getAlamat());
            ps.setInt(4, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Pelanggan p) throws SQLException, LaundryException {
        int dipakai = Koneksi.hitung("SELECT COUNT(*) FROM transaksi WHERE id_pelanggan = ?", p.getId());
        if (dipakai > 0) {
            throw new DataTerpakaiException("Pelanggan \"" + p.getNama() + "\"", dipakai);
        }
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan = ?")) {
            ps.setInt(1, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Pelanggan> cari(String kataKunci) throws SQLException {
        String sql = "SELECT id_pelanggan, nama, no_hp, alamat FROM pelanggan "
                + "WHERE nama LIKE ? OR no_hp LIKE ? OR alamat LIKE ? ORDER BY nama";
        String pola = "%" + kataKunci + "%";
        List<Pelanggan> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"),
                            rs.getString("no_hp"), rs.getString("alamat")));
                }
            }
        }
        return hasil;
    }
}
