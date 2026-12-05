package laundry.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import laundry.dao.Crudable;
import laundry.exception.LaundryException;

/**
 * Halaman master data generik: tabel + cari + tambah/ubah/hapus.
 * Dipakai ulang oleh Pelanggan, Layanan, dan Pewangi lewat interface Crudable.
 */
public abstract class MasterPanel<T> extends PanelHalaman {

    /** Satu aksi database yang mungkin melempar SQLException atau LaundryException. */
    private interface Aksi {
        void jalankan() throws SQLException, LaundryException;
    }

    private final Crudable<T> dao;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final JTextField txtCari = new JTextField(20);
    private List<T> data = new ArrayList<>();

    protected MasterPanel(String judul, Crudable<T> dao, String[] kolom) {
        this.dao = dao;
        this.model = Tema.modelTabel(kolom);
        this.tabel = new JTable(model);
        Tema.gayaiTabel(tabel);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // atas: judul + kotak cari
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(Tema.judul(judul), BorderLayout.WEST);
        JPanel cari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        cari.add(new JLabel("Cari:"));
        cari.add(txtCari);
        javax.swing.JButton btnCari = Tema.tombol("Cari");
        cari.add(btnCari);
        atas.add(cari, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // bawah: tombol CRUD
        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        javax.swing.JButton btnTambah = Tema.tombol("Tambah");
        javax.swing.JButton btnUbah = Tema.tombol("Ubah");
        javax.swing.JButton btnHapus = Tema.tombol("Hapus", Tema.MERAH);
        bawah.add(btnTambah);
        bawah.add(btnUbah);
        bawah.add(btnHapus);
        add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> segarkan());
        txtCari.addActionListener(e -> segarkan());
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
    }

    // ---------- yang harus diisi oleh subclass ----------

    /** Isi satu baris tabel dari satu objek. */
    protected abstract Object[] barisTabel(T obj);

    /** Tampilkan form. lama == null berarti Tambah. Kembalikan null bila dibatalkan. */
    protected abstract T tampilkanForm(T lama);

    // ---------- fungsi bantu untuk form ----------

    protected JPanel susunForm(String[] label, JComponent[] isian) {
        JPanel p = new JPanel(new GridLayout(label.length, 2, 8, 8));
        for (int i = 0; i < label.length; i++) {
            p.add(new JLabel(label[i]));
            p.add(isian[i]);
        }
        return p;
    }

    /**
     * Tampilkan dialog form dan ulangi selama validasi gagal.
     * pembuat melempar IllegalArgumentException bila isian tidak valid.
     */
    protected T bukaForm(String judul, JPanel form, Supplier<T> pembuat) {
        while (true) {
            int r = JOptionPane.showConfirmDialog(this, form, judul,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return pembuat.get();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Data tidak valid",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    // ---------- logika halaman ----------

    @Override
    public void segarkan() {
        try {
            data = dao.cari(txtCari.getText().trim());
        } catch (SQLException e) {
            errorDatabase(e);
            return;
        }
        model.setRowCount(0);
        for (T obj : data) {
            model.addRow(barisTabel(obj));
        }
    }

    private T terpilih() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            peringatan("Pilih salah satu baris di tabel terlebih dahulu.");
            return null;
        }
        return data.get(i);
    }

    private void aksiTambah() {
        T baru = tampilkanForm(null);
        if (baru != null) {
            eksekusi(() -> dao.tambah(baru), "Data berhasil ditambahkan.");
        }
    }

    private void aksiUbah() {
        T lama = terpilih();
        if (lama == null) {
            return;
        }
        T baru = tampilkanForm(lama);
        if (baru != null) {
            eksekusi(() -> dao.ubah(baru), "Data berhasil diubah.");
        }
    }

    private void aksiHapus() {
        T lama = terpilih();
        if (lama == null) {
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus data ini?", "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (ok == JOptionPane.YES_OPTION) {
            eksekusi(() -> dao.hapus(lama), "Data berhasil dihapus.");
        }
    }

    private void eksekusi(Aksi aksi, String pesanSukses) {
        try {
            aksi.jalankan();
            segarkan();
            info(pesanSukses);
        } catch (LaundryException e) {
            aturanBisnis(e.getMessage());
        } catch (SQLException e) {
            errorDatabase(e);
        }
    }
}
