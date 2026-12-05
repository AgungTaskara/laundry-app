package laundry.model;

public class User {

    public static final String ADMIN = "ADMIN";
    public static final String PETUGAS = "PETUGAS";

    private final int id;
    private final String username;
    private final String namaLengkap;
    private final String role;

    public User(int id, String username, String namaLengkap, String role) {
        this.id = id;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getRole() { return role; }
    public boolean isAdmin() { return ADMIN.equals(role); }
}
