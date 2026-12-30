package kedaikopi.model;

/**
 * Model entitas pengguna aplikasi (ADMIN / KASIR).
 */
public class Pengguna {
    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String role;
    private boolean aktif;

    public Pengguna() {
        this.aktif = true;
    }

    public Pengguna(int idPengguna, String username, String passwordHash, String namaLengkap, String role, boolean aktif) {
        setIdPengguna(idPengguna);
        setUsername(username);
        setPasswordHash(passwordHash);
        setNamaLengkap(namaLengkap);
        setRole(role);
        setAktif(aktif);
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        if (idPengguna < 0) {
            throw new IllegalArgumentException("ID pengguna tidak boleh negatif.");
        }
        this.idPengguna = idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.trim().isEmpty()) {
            throw new IllegalArgumentException("Password hash tidak boleh kosong.");
        }
        this.passwordHash = passwordHash.trim();
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        if (namaLengkap == null || namaLengkap.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong.");
        }
        this.namaLengkap = namaLengkap.trim();
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        if (role == null || (!role.equalsIgnoreCase("ADMIN") && !role.equalsIgnoreCase("KASIR"))) {
            throw new IllegalArgumentException("Role harus ADMIN atau KASIR.");
        }
        this.role = role.toUpperCase();
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }
}
