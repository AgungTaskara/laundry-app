package laundry.ui;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

import laundry.dao.PelangganDAO;
import laundry.model.Pelanggan;

/** MASTER DATA 1: Pelanggan. */
public class PelangganPanel extends MasterPanel<Pelanggan> {

    public PelangganPanel() {
        super("Data Pelanggan", new PelangganDAO(), new String[]{"ID", "Nama", "No. HP", "Alamat"});
    }

    @Override
    protected Object[] barisTabel(Pelanggan p) {
        return new Object[]{p.getId(), p.getNama(), p.getNoHp(), p.getAlamat()};
    }

    @Override
    protected Pelanggan tampilkanForm(Pelanggan lama) {
        JTextField txtNama = new JTextField(lama == null ? "" : lama.getNama(), 22);
        JTextField txtHp = new JTextField(lama == null ? "" : lama.getNoHp());
        JTextField txtAlamat = new JTextField(lama == null ? "" : lama.getAlamat());

        JPanel form = susunForm(new String[]{"Nama", "No. HP", "Alamat"},
                new JComponent[]{txtNama, txtHp, txtAlamat});

        return bukaForm(lama == null ? "Tambah Pelanggan" : "Ubah Pelanggan", form, () -> {
            String nama = txtNama.getText().trim();
            String hp = txtHp.getText().trim();
            String alamat = txtAlamat.getText().trim();
            if (nama.isEmpty()) {
                throw new IllegalArgumentException("Nama wajib diisi.");
            }
            if (!hp.matches("\\d{8,15}")) {
                throw new IllegalArgumentException("No. HP harus berupa angka 8-15 digit.");
            }
            if (alamat.isEmpty()) {
                throw new IllegalArgumentException("Alamat wajib diisi.");
            }
            return new Pelanggan(lama == null ? 0 : lama.getId(), nama, hp, alamat);
        });
    }
}
