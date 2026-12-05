package laundry.ui;

import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Dasar semua halaman di jendela utama. segarkan() dipanggil tiap halaman dibuka. */
public abstract class PanelHalaman extends JPanel {

    public abstract void segarkan();

    protected void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    /** Pelanggaran aturan bisnis (custom exception) ditampilkan sebagai peringatan. */
    protected void aturanBisnis(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Aturan bisnis", JOptionPane.WARNING_MESSAGE);
    }

    protected void errorDatabase(SQLException e) {
        JOptionPane.showMessageDialog(this, "Terjadi kesalahan database:\n" + e.getMessage(),
                "Kesalahan database", JOptionPane.ERROR_MESSAGE);
    }
}
