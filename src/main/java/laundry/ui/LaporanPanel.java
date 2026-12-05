package laundry.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import laundry.dao.LaporanDAO;
import laundry.exception.PeriodeTidakValidException;
import laundry.util.Format;

/** LAPORAN pendapatan dengan filter periode: daftar transaksi + rekap per layanan. */
public class LaporanPanel extends PanelHalaman {

    private final JSpinner spDari = buatSpinner(LocalDate.now().withDayOfMonth(1));
    private final JSpinner spSampai = buatSpinner(LocalDate.now());
    private final JLabel lblRingkasan = new JLabel(" ");

    private final DefaultTableModel modelTrx =
            Tema.modelTabel(new String[]{"No. Nota", "Tanggal", "Pelanggan", "Petugas", "Total"});
    private final DefaultTableModel modelRekap =
            Tema.modelTabel(new String[]{"Layanan", "Jenis", "Jml Transaksi", "Total Jumlah", "Pendapatan"});

    private final LaporanDAO dao = new LaporanDAO();

    public LaporanPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // ===== atas: judul + filter periode =====
        JPanel atas = new JPanel(new BorderLayout());
        atas.add(Tema.judul("Laporan Pendapatan"), BorderLayout.WEST);
        JPanel filter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filter.add(new JLabel("Dari:"));
        filter.add(spDari);
        filter.add(new JLabel("Sampai:"));
        filter.add(spSampai);
        JButton btnTampil = Tema.tombol("Tampilkan");
        filter.add(btnTampil);
        atas.add(filter, BorderLayout.EAST);
        add(atas, BorderLayout.NORTH);

        // ===== tengah: dua tabel =====
        JTable tabelTrx = new JTable(modelTrx);
        JTable tabelRekap = new JTable(modelRekap);
        Tema.gayaiTabel(tabelTrx);
        Tema.gayaiTabel(tabelRekap);

        JPanel pTrx = new JPanel(new BorderLayout());
        pTrx.setBorder(BorderFactory.createTitledBorder("Daftar transaksi pada periode"));
        pTrx.add(new JScrollPane(tabelTrx));
        JPanel pRekap = new JPanel(new BorderLayout());
        pRekap.setBorder(BorderFactory.createTitledBorder("Rekap pendapatan per layanan"));
        pRekap.add(new JScrollPane(tabelRekap));

        JPanel tengah = new JPanel(new GridLayout(2, 1, 0, 10));
        tengah.add(pTrx);
        tengah.add(pRekap);
        add(tengah, BorderLayout.CENTER);

        // ===== bawah: ringkasan =====
        lblRingkasan.setFont(lblRingkasan.getFont().deriveFont(Font.BOLD, 16f));
        lblRingkasan.setForeground(Tema.NAVY);
        add(lblRingkasan, BorderLayout.SOUTH);

        btnTampil.addActionListener(e -> tampilkan());
    }

    @Override
    public void segarkan() {
        tampilkan();
    }

    private void tampilkan() {
        try {
            LaporanDAO.Hasil h = dao.susun(ambilTanggal(spDari), ambilTanggal(spSampai));

            modelTrx.setRowCount(0);
            for (Object[] r : h.daftarTransaksi) {
                Timestamp tgl = (Timestamp) r[1];
                modelTrx.addRow(new Object[]{r[0], tgl.toLocalDateTime().format(Format.TANGGAL_JAM),
                        r[2], r[3], Format.rupiah((Double) r[4])});
            }
            modelRekap.setRowCount(0);
            for (Object[] r : h.rekapPerLayanan) {
                modelRekap.addRow(new Object[]{r[0], r[1], r[2], Format.angka((Double) r[3]),
                        Format.rupiah((Double) r[4])});
            }
            lblRingkasan.setText("Jumlah transaksi: " + h.jumlahTransaksi
                    + "     |     Total pendapatan: " + Format.rupiah(h.totalPendapatan));
        } catch (PeriodeTidakValidException e) {
            aturanBisnis(e.getMessage());
        } catch (SQLException e) {
            errorDatabase(e);
        }
    }

    private static JSpinner buatSpinner(LocalDate awal) {
        Date d = Date.from(awal.atStartOfDay(ZoneId.systemDefault()).toInstant());
        JSpinner sp = new JSpinner(new SpinnerDateModel(d, null, null, Calendar.DAY_OF_MONTH));
        sp.setEditor(new JSpinner.DateEditor(sp, "yyyy-MM-dd"));
        return sp;
    }

    private static LocalDate ambilTanggal(JSpinner sp) {
        return ((Date) sp.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
