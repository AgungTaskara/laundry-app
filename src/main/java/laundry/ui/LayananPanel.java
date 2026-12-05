package laundry.ui;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

import laundry.dao.LayananDAO;
import laundry.model.Layanan;
import laundry.model.LayananFactory;
import laundry.util.Format;

/** MASTER DATA 2: Layanan (pilihan jenis menentukan subclass Kiloan / Satuan / Express). */
public class LayananPanel extends MasterPanel<Layanan> {

    public LayananPanel() {
        super("Data Layanan", new LayananDAO(),
                new String[]{"ID", "Nama", "Jenis", "Harga Dasar", "Satuan", "Cara Hitung"});
    }

    @Override
    protected Object[] barisTabel(Layanan l) {
        return new Object[]{l.getId(), l.getNama(), l.getJenis(), Format.rupiah(l.getHargaDasar()),
                l.getSatuan(), l.getKeterangan()};
    }

    @Override
    protected Layanan tampilkanForm(Layanan lama) {
        JTextField txtNama = new JTextField(lama == null ? "" : lama.getNama(), 22);
        JComboBox<String> cmbJenis = new JComboBox<>(LayananFactory.DAFTAR_JENIS);
        JTextField txtHarga = new JTextField(lama == null ? "" : Format.angka(lama.getHargaDasar()));
        if (lama != null) {
            cmbJenis.setSelectedItem(lama.getJenis());
        }

        JPanel form = susunForm(new String[]{"Nama layanan", "Jenis", "Harga dasar (Rp)"},
                new JComponent[]{txtNama, cmbJenis, txtHarga});

        return bukaForm(lama == null ? "Tambah Layanan" : "Ubah Layanan", form, () -> {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                throw new IllegalArgumentException("Nama layanan wajib diisi.");
            }
            double harga;
            try {
                harga = Double.parseDouble(txtHarga.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Harga dasar harus berupa angka.");
            }
            if (harga <= 0) {
                throw new IllegalArgumentException("Harga dasar harus lebih dari 0.");
            }
            return LayananFactory.buat(lama == null ? 0 : lama.getId(), nama, harga,
                    (String) cmbJenis.getSelectedItem());
        });
    }
}
