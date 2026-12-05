package laundry.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Pengaturan koneksi database.
 * Ubah USER / PASSWORD di bawah sesuai MySQL di komputer kamu.
 */
public final class Koneksi {

    private static final String URL =
            "jdbc:mysql://localhost:3306/db_laundry?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Makassar";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // XAMPP default: kosong

    private Koneksi() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Helper: jalankan "SELECT COUNT(*) ... WHERE kolom = ?" dan kembalikan angkanya. */
    public static int hitung(String sql, int parameter) throws SQLException {
        try (Connection c = getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, parameter);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
