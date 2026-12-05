package laundry;

import javax.swing.SwingUtilities;

import laundry.ui.LoginFrame;

/** Titik masuk aplikasi. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
