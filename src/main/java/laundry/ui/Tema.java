package laundry.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Warna dan gaya umum supaya semua halaman terlihat seragam. */
public final class Tema {

    public static final Color NAVY = new Color(0x1B2A4A);
    public static final Color BIRU = new Color(0x2F5DA8);
    public static final Color BIRU_MUDA = new Color(0xEAF0FA);
    public static final Color MERAH = new Color(0xB3382C);

    private Tema() { }

    public static JLabel judul(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 20f));
        l.setForeground(NAVY);
        return l;
    }

    public static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        return b;
    }

    public static JButton tombol(String teks) {
        return tombol(teks, BIRU);
    }

    /** Tabel read-only dengan header berwarna navy. */
    public static DefaultTableModel modelTabel(String[] kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static void gayaiTabel(JTable t) {
        t.setRowHeight(26);
        t.setSelectionBackground(new Color(0xBBD0F2));
        t.setSelectionForeground(Color.BLACK);
        t.setGridColor(new Color(0xDDDDDD));
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
                l.setBackground(NAVY);
                l.setForeground(Color.WHITE);
                l.setFont(l.getFont().deriveFont(Font.BOLD));
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setOpaque(true);
                return l;
            }
        });
    }
}
