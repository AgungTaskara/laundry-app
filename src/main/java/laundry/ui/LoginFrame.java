package laundry.ui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import laundry.dao.UserDAO;
import laundry.exception.LoginGagalException;
import laundry.model.User;

/** Halaman login. Setelah berhasil, MainFrame menampilkan menu sesuai peran (Admin / Petugas). */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername = new JTextField(16);
    private final JPasswordField txtPassword = new JPasswordField(16);

    public LoginFrame() {
        setTitle("Login - Aplikasi Laundry");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel judul = Tema.judul("Aplikasi Laundry");
        judul.setHorizontalAlignment(SwingConstants.CENTER);
        isi.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0; g.gridy = 0;
        form.add(new JLabel("Username"), g);
        g.gridx = 1;
        form.add(txtUsername, g);
        g.gridx = 0; g.gridy = 1;
        form.add(new JLabel("Password"), g);
        g.gridx = 1;
        form.add(txtPassword, g);
        isi.add(form, BorderLayout.CENTER);

        JButton btnLogin = Tema.tombol("Masuk");
        isi.add(btnLogin, BorderLayout.SOUTH);

        setContentPane(isi);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);

        getRootPane().setDefaultButton(btnLogin);       // tekan Enter = login
        btnLogin.addActionListener(e -> login());
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Perhatian", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            User user = new UserDAO().login(username, password);
            new MainFrame(user).setVisible(true);
            dispose();
        } catch (LoginGagalException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login gagal", JOptionPane.WARNING_MESSAGE);
            txtPassword.setText("");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat terhubung ke database.\n"
                            + "Pastikan MySQL aktif dan file sql/schema.sql sudah di-import.\n\n" + e.getMessage(),
                    "Kesalahan database", JOptionPane.ERROR_MESSAGE);
        }
    }
}
