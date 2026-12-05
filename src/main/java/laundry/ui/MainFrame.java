package laundry.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import laundry.model.User;

/**
 * Jendela utama. MENU DIBEDAKAN BERDASARKAN PERAN:
 *  - ADMIN   : Transaksi, Pelanggan, Layanan, Pewangi, Laporan
 *  - PETUGAS : Transaksi, Pelanggan
 * Halaman yang tidak boleh diakses bahkan tidak pernah dibuat untuk Petugas.
 */
public class MainFrame extends JFrame {

    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final JPanel sidebar = new JPanel();
    private final Map<String, PanelHalaman> halaman = new LinkedHashMap<>();

    public MainFrame(User user) {
        setTitle("Aplikasi Laundry - " + user.getNamaLengkap() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 680);
        setLocationRelativeTo(null);

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Tema.NAVY);
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        sidebar.setPreferredSize(new Dimension(190, 0));

        JLabel app = new JLabel("LAUNDRY");
        app.setForeground(Color.WHITE);
        app.setFont(app.getFont().deriveFont(Font.BOLD, 22f));
        sidebar.add(app);

        JLabel info = new JLabel("<html>" + user.getNamaLengkap() + "<br>Peran: " + user.getRole() + "</html>");
        info.setForeground(new Color(0xC9D6EE));
        sidebar.add(Box.createVerticalStrut(6));
        sidebar.add(info);
        sidebar.add(Box.createVerticalStrut(24));

        // ----- menu untuk semua peran -----
        tambahMenu("Transaksi", new TransaksiPanel(user));
        tambahMenu("Pelanggan", new PelangganPanel());

        // ----- menu khusus Admin -----
        if (user.isAdmin()) {
            tambahMenu("Layanan", new LayananPanel());
            tambahMenu("Pewangi", new PewangiPanel());
            tambahMenu("Laporan", new LaporanPanel());
        }

        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = Tema.tombol("Logout", Tema.MERAH);
        btnLogout.setAlignmentX(LEFT_ALIGNMENT);
        btnLogout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);
        add(isi, BorderLayout.CENTER);

        tampilkan("Transaksi");
    }

    private void tambahMenu(String nama, PanelHalaman panel) {
        halaman.put(nama, panel);
        isi.add(panel, nama);

        JButton b = Tema.tombol(nama, Tema.BIRU);
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        b.addActionListener(e -> tampilkan(nama));
        sidebar.add(b);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private void tampilkan(String nama) {
        halaman.get(nama).segarkan();
        kartu.show(isi, nama);
    }
}
