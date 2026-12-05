package laundry.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import laundry.config.Koneksi;
import laundry.exception.LoginGagalException;
import laundry.model.User;
import laundry.util.Keamanan;

public class UserDAO {

    public User login(String username, String password) throws SQLException, LoginGagalException {
        String sql = "SELECT id_user, username, nama_lengkap, role FROM users "
                + "WHERE username = ? AND password = ?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Keamanan.hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id_user"), rs.getString("username"),
                            rs.getString("nama_lengkap"), rs.getString("role"));
                }
            }
        }
        throw new LoginGagalException();
    }
}
