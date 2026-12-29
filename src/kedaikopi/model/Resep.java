package kedaikopi.model;

/**
 * Model komposisi resep (relasi many-to-many antara menu dan bahan).
 */
public class Resep {
    private int idResep;
    private int idMenu;
    private int idBahan;
    private double jumlahPakai;
    private String namaMenu;
    private String namaBahan;
    private String satuan;

    public Resep() {
    }

    public Resep(int idResep, int idMenu, int idBahan, double jumlahPakai) {
        setIdResep(idResep);
        setIdMenu(idMenu);
        setIdBahan(idBahan);
        setJumlahPakai(jumlahPakai);
    }

    public int getIdResep() {
        return idResep;
    }

    public void setIdResep(int idResep) {
        if (idResep < 0) {
            throw new IllegalArgumentException("ID resep tidak boleh negatif.");
        }
        this.idResep = idResep;
    }

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        if (idMenu < 0) {
            throw new IllegalArgumentException("ID menu tidak boleh negatif.");
        }
        this.idMenu = idMenu;
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        if (idBahan < 0) {
            throw new IllegalArgumentException("ID bahan tidak boleh negatif.");
        }
        this.idBahan = idBahan;
    }

    public double getJumlahPakai() {
        return jumlahPakai;
    }

    public void setJumlahPakai(double jumlahPakai) {
        if (jumlahPakai <= 0) {
            throw new IllegalArgumentException("Jumlah pakai bahan dalam resep harus lebih dari 0.");
        }
        this.jumlahPakai = jumlahPakai;
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        this.namaMenu = namaMenu;
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        this.namaBahan = namaBahan;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }
}
