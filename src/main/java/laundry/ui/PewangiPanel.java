package laundry.ui;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

import laundry.dao.PewangiDAO;
import laundry.model.Pewangi;

/** MASTER DATA 3: Pewangi (punya stok, dipakai aturan bisnis di transaksi). */
public class PewangiPanel extends MasterPanel<Pewangi> {

    public PewangiPanel() {
        super("Data Pewangi", new PewangiDAO(), new String[]{"ID", "Nama Pewangi", "Stok (sachet)"});
    }

    @Override
    protected Object[] barisTabel(Pewangi p) {
        return new Object[]{p.getId(), p.getNama(), p.getStok()};
    }

    @Override
    protected Pewangi tampilkanForm(Pewangi lama) {
        JTextField txtNama = new JTextField(lama == null ? "" : lama.getNama(), 20);
        JTextField txtStok = new JTextField(lama == null ? "" : String.valueOf(lama.getStok()));

        JPanel form = susunForm(new String[]{"Nama pewangi", "Stok (sachet)"},
                new JComponent[]{txtNama, txtStok});

        return bukaForm(lama == null ? "Tambah Pewangi" : "Ubah Pewangi", form, () -> {
            String nama = txtNama.getText().trim();
            if (nama.isEmpty()) {
                throw new IllegalArgumentException("Nama pewangi wajib diisi.");
            }
            int stok;
            try {
                stok = Integer.parseInt(txtStok.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Stok harus berupa bilangan bulat.");
            }
            if (stok < 0) {
                throw new IllegalArgumentException("Stok tidak boleh negatif.");
            }
            return new Pewangi(lama == null ? 0 : lama.getId(), nama, stok);
        });
    }
}
