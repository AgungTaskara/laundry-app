package laundry.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import laundry.dao.LayananDAO;
import laundry.dao.PelangganDAO;
import laundry.dao.PewangiDAO;
import laundry.dao.TransaksiDAO;
import laundry.exception.LaundryException;
import laundry.model.DetailTransaksi;
import laundry.model.JenisPakaian;
import laundry.model.Layanan;
import laundry.model.LayananSatuan;
import laundry.model.Pelanggan;
import laundry.model.Pewangi;
import laundry.model.Transaksi;
import laundry.model.User;
import laundry.util.Format;

/**
 * TRANSAKSI MASTER-DETAIL:
 *  - header : pelanggan, tanggal, petugas, bagian KILOAN (layanan + total berat semua pakaian campur)
 *  - detail : (a) rincian pakaian kiloan = catatan/checklist, Rp0
 *             (b) item satuan (bedcover, jas, ...) = dihitung per pcs
 * Harga kiloan HANYA dari total berat. Rincian pakaian tidak menambah biaya.
 */
public class TransaksiPanel extends PanelHalaman {

    private final User user;
    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Layanan> cmbKiloan = new JComboBox<>();
    private final JComboBox<Pewangi> cmbPewangi = new JComboBox<>();
    private final JTextField txtBerat = new JTextField("0", 6);
    /** Satu dropdown: isinya JenisPakaian (catatan kiloan, Rp0) dan Layanan satuan (dihitung per pcs). */
    private final JComboBox<Object> cmbItem = new JComboBox<>();
    private final JTextField txtPcs = new JTextField("1", 4);
    private final JLabel lblTanggal = new JLabel();
    private final JLabel lblHargaKiloan = new JLabel("Harga kiloan: Rp 0");
    private final JLabel lblTotal = new JLabel("Total: Rp 0");

    private final DefaultTableModel model =
            Tema.modelTabel(new String[]{"Item", "Jumlah", "Jenis", "Biaya"});
    private final JTable tabel = new JTable(model);
    private final List<DetailTransaksi> detail = new ArrayList<>();

    public TransaksiPanel(User user) {
        this.user = user;
        Tema.gayaiTabel(tabel);

        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel atas = new JPanel();
        atas.setLayout(new BoxLayout(atas, BoxLayout.Y_AXIS));

        JLabel judul = Tema.judul("Transaksi Laundry");
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);
        atas.add(judul);

        // --- header ---
        JPanel header = kotak("Header transaksi");
        header.add(new JLabel("Pelanggan:"));
        header.add(cmbPelanggan);
        header.add(new JLabel("   Tanggal:"));
        header.add(lblTanggal);
        header.add(new JLabel("   Petugas:"));
        header.add(new JLabel(user.getNamaLengkap()));
        atas.add(header);

        // --- bagian kiloan: layanan + total berat (SATU kali untuk semua pakaian campur) ---
        JPanel kiloan = kotak("Cucian kiloan campur (isi 0 kg jika tidak ada)");
        kiloan.add(new JLabel("Layanan:"));
        kiloan.add(cmbKiloan);
        kiloan.add(new JLabel("Total berat (kg):"));
        kiloan.add(txtBerat);
        kiloan.add(new JLabel("Pewangi:"));
        kiloan.add(cmbPewangi);
        atas.add(kiloan);

        // --- rincian pakaian + item satuan dalam SATU bagian ---
        JPanel rincian = kotak("Rincian pakaian dan item satuan");
        rincian.add(new JLabel("Item:"));
        cmbItem.setPrototypeDisplayValue("Satuan - Bedcover / Selimut (Rp 25.000/pcs)     ");
        cmbItem.setRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                String teks = String.valueOf(value);
                if (value instanceof JenisPakaian) {
                    teks = "Kiloan - " + ((JenisPakaian) value).getLabel() + " (tanpa biaya)";
                } else if (value instanceof Layanan) {
                    Layanan l = (Layanan) value;
                    teks = "Satuan - " + l.getNama() + " (" + Format.rupiah(l.getHargaDasar()) + "/pcs)";
                }
                return super.getListCellRendererComponent(list, teks, index, selected, focus);
            }
        });
        rincian.add(cmbItem);
        rincian.add(new JLabel("Jumlah (pcs):"));
        rincian.add(txtPcs);
        JButton btnTambah = Tema.tombol("Tambah Baris");
        rincian.add(btnTambah);
        atas.add(rincian);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        // ===== bawah: total + tombol =====
        JPanel bawah = new JPanel(new BorderLayout());
        lblHargaKiloan.setFont(lblHargaKiloan.getFont().deriveFont(Font.PLAIN, 13f));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 18f));
        lblTotal.setForeground(Tema.NAVY);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        kiri.add(lblTotal);
        kiri.add(lblHargaKiloan);
        bawah.add(kiri, BorderLayout.WEST);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnHapusBaris = Tema.tombol("Hapus Baris", Tema.MERAH);
        JButton btnKosongkan = Tema.tombol("Kosongkan", Tema.MERAH);
        JButton btnSimpan = Tema.tombol("Simpan Transaksi");
        tombol.add(btnHapusBaris);
        tombol.add(btnKosongkan);
        tombol.add(btnSimpan);
        bawah.add(tombol, BorderLayout.EAST);
        add(bawah, BorderLayout.SOUTH);

        btnTambah.addActionListener(e -> tambahItem());
        btnHapusBaris.addActionListener(e -> hapusBaris());
        btnKosongkan.addActionListener(e -> kosongkan());
        btnSimpan.addActionListener(e -> simpan());

        cmbKiloan.addActionListener(e -> hitungTotal());
        txtBerat.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { hitungTotal(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { hitungTotal(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { hitungTotal(); }
        });
    }

    private static JPanel kotak(String judul) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        p.setBorder(BorderFactory.createTitledBorder(judul));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    /** Muat ulang pilihan master (pelanggan/layanan/pewangi) tiap halaman dibuka. */
    @Override
    public void segarkan() {
        try {
            cmbPelanggan.removeAllItems();
            for (Pelanggan p : new PelangganDAO().cari("")) {
                cmbPelanggan.addItem(p);
            }
            cmbKiloan.removeAllItems();
            cmbItem.removeAllItems();
            for (JenisPakaian jp : JenisPakaian.values()) {
                cmbItem.addItem(jp);                // catatan kiloan
            }
            for (Layanan l : new LayananDAO().cari("")) {
                if (l instanceof LayananSatuan) {
                    cmbItem.addItem(l);             // item satuan
                } else {
                    cmbKiloan.addItem(l);       // kiloan dan express (dihitung per kg)
                }
            }
            cmbPewangi.removeAllItems();
            cmbPewangi.addItem(Pewangi.tanpaPewangi());
            for (Pewangi p : new PewangiDAO().cari("")) {
                cmbPewangi.addItem(p);
            }
        } catch (SQLException e) {
            errorDatabase(e);
        }
        lblTanggal.setText(LocalDateTime.now().format(Format.TANGGAL_JAM));
        hitungTotal();
    }

    /** Berat kiloan: 0 jika kosong/0, -1 jika tidak valid. */
    private double bacaBerat() {
        String teks = txtBerat.getText().trim().replace(',', '.');
        if (teks.isEmpty()) {
            return 0;
        }
        try {
            double v = Double.parseDouble(teks);
            return v < 0 ? -1 : v;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int bacaPcs(JTextField f) {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private double hargaKiloan() {
        Layanan l = (Layanan) cmbKiloan.getSelectedItem();
        double berat = bacaBerat();
        return (l == null || berat <= 0) ? 0 : l.hitungHarga(berat);
    }

    private void hitungTotal() {
        double kiloan = hargaKiloan();
        double satuan = 0;
        for (DetailTransaksi d : detail) {
            satuan += d.getSubtotal();
        }
        lblHargaKiloan.setText("(kiloan " + Format.rupiah(kiloan) + " + satuan " + Format.rupiah(satuan) + ")");
        lblTotal.setText("Total: " + Format.rupiah(kiloan + satuan));
    }

    /** Satu tombol untuk dua macam baris: pakaian kiloan (catatan, Rp0) atau item satuan (per pcs). */
    private void tambahItem() {
        Object pilihan = cmbItem.getSelectedItem();
        if (pilihan == null) {
            peringatan("Pilih item dulu.");
            return;
        }
        int pcs = bacaPcs(txtPcs);
        if (pcs <= 0) {
            peringatan("Jumlah (pcs) harus bilangan bulat lebih dari 0.");
            return;
        }
        if (pilihan instanceof Layanan) {
            detail.add(DetailTransaksi.satuan((Layanan) pilihan, pcs));
        } else {
            detail.add(DetailTransaksi.catatan((JenisPakaian) pilihan, pcs));
        }
        txtPcs.setText("1");
        tampilkanDetail();
    }

    private void hapusBaris() {
        int i = tabel.getSelectedRow();
        if (i < 0) {
            peringatan("Pilih baris yang mau dihapus.");
            return;
        }
        detail.remove(i);
        tampilkanDetail();
    }

    private void kosongkan() {
        detail.clear();
        txtBerat.setText("0");
        tampilkanDetail();
    }

    private void tampilkanDetail() {
        model.setRowCount(0);
        for (DetailTransaksi d : detail) {
            model.addRow(new Object[]{
                    d.getNama(),
                    d.getJumlahPcs() + " pcs",
                    d.isSatuan() ? "Satuan" : "Catatan kiloan",
                    d.isSatuan() ? Format.rupiah(d.getSubtotal()) : "-"});
        }
        hitungTotal();
    }

    private void simpan() {
        Pelanggan pelanggan = (Pelanggan) cmbPelanggan.getSelectedItem();
        if (pelanggan == null) {
            peringatan("Pilih pelanggan dulu. Jika belum ada, tambahkan di menu Pelanggan.");
            return;
        }
        double berat = bacaBerat();
        if (berat < 0) {
            peringatan("Total berat harus berupa angka (0 jika tidak ada cucian kiloan).");
            return;
        }
        Layanan kiloan = (Layanan) cmbKiloan.getSelectedItem();
        if (berat > 0 && kiloan == null) {
            peringatan("Belum ada layanan kiloan. Admin perlu mengisi master layanan dulu.");
            return;
        }
        Pewangi pewangi = (Pewangi) cmbPewangi.getSelectedItem();
        if (pewangi != null && pewangi.isTanpaPewangi()) {
            pewangi = null;
        }
        Transaksi t = new Transaksi(pelanggan, user, kiloan, berat, pewangi);
        for (DetailTransaksi d : detail) {
            t.tambahDetail(d);
        }
        try {
            transaksiDAO.simpan(t);       // bisa melempar custom exception (aturan bisnis)
        } catch (LaundryException e) {
            aturanBisnis(e.getMessage());
            return;
        } catch (SQLException e) {
            errorDatabase(e);
            return;
        }
        tampilkanNota(t);
        kosongkan();
        segarkan();                        // stok pewangi di combo ikut diperbarui
    }

    private void tampilkanNota(Transaksi t) {
        StringBuilder sb = new StringBuilder();
        sb.append("===== NOTA LAUNDRY =====\n");
        sb.append("No. Nota : ").append(t.getNoNota()).append('\n');
        sb.append("Tanggal  : ").append(t.getTanggal().format(Format.TANGGAL_JAM)).append('\n');
        sb.append("Pelanggan: ").append(t.getPelanggan().getNama()).append('\n');
        sb.append("Petugas  : ").append(t.getPetugas().getNamaLengkap()).append('\n');
        sb.append("------------------------\n");
        if (t.adaKiloan()) {
            sb.append("KILOAN   : ").append(t.getLayananKiloan().getNama()).append('\n');
            sb.append("Berat    : ").append(Format.angka(t.getBeratKg())).append(" kg");
            if (t.getPewangi() != null) {
                sb.append(" + ").append(t.getPewangi().getNama());
            }
            sb.append("  = ").append(Format.rupiah(t.getHargaKiloan())).append('\n');
            sb.append("Rincian pakaian (catatan, Rp0):\n");
            for (DetailTransaksi d : t.getDetail()) {
                if (!d.isSatuan()) {
                    sb.append("  - ").append(d.getNama()).append(" x ").append(d.getJumlahPcs()).append(" pcs\n");
                }
            }
        }
        boolean adaSatuan = false;
        for (DetailTransaksi d : t.getDetail()) {
            if (d.isSatuan()) {
                if (!adaSatuan) {
                    sb.append("SATUAN:\n");
                    adaSatuan = true;
                }
                sb.append("  ").append(d.getNama()).append(" x ").append(d.getJumlahPcs())
                  .append(" pcs = ").append(Format.rupiah(d.getSubtotal())).append('\n');
            }
        }
        sb.append("------------------------\n");
        sb.append("TOTAL    : ").append(Format.rupiah(t.getTotal())).append('\n');

        JTextArea area = new JTextArea(sb.toString());
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Transaksi berhasil disimpan",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
