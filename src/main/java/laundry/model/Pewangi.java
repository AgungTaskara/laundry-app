package laundry.model;

public class Pewangi {

    private int id;
    private String nama;
    private int stok;

    public Pewangi(int id, String nama, int stok) {
        this.id = id;
        this.nama = nama;
        this.stok = stok;
    }

    /** Objek penanda "tanpa pewangi" untuk combo box (id = 0, tidak disimpan ke database). */
    public static Pewangi tanpaPewangi() {
        return new Pewangi(0, "(tanpa pewangi)", 0);
    }

    public boolean isTanpaPewangi() { return id == 0; }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public int getStok() { return stok; }

    public void setId(int id) { this.id = id; }
    public void setNama(String nama) { this.nama = nama; }
    public void setStok(int stok) { this.stok = stok; }

    @Override
    public String toString() {
        return isTanpaPewangi() ? nama : nama + " (stok " + stok + ")";
    }
}
