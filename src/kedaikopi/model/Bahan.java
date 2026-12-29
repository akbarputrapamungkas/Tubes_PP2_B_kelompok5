package kedaikopi.model;

/**
 * Model master bahan baku kedai kopi.
 */
public class Bahan {
    private int idBahan;
    private String kodeBahan;
    private String namaBahan;
    private String satuan;
    private double stok;
    private double stokMinimum;
    private double hargaSatuan;

    public Bahan() {
    }

    public Bahan(int idBahan, String kodeBahan, String namaBahan, String satuan,
                 double stok, double stokMinimum, double hargaSatuan) {
        setIdBahan(idBahan);
        setKodeBahan(kodeBahan);
        setNamaBahan(namaBahan);
        setSatuan(satuan);
        setStok(stok);
        setStokMinimum(stokMinimum);
        setHargaSatuan(hargaSatuan);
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

    public String getKodeBahan() {
        return kodeBahan;
    }

    public void setKodeBahan(String kodeBahan) {
        if (kodeBahan == null || kodeBahan.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode bahan tidak boleh kosong.");
        }
        this.kodeBahan = kodeBahan.trim().toUpperCase();
    }

    public String getNamaBahan() {
        return namaBahan;
    }

    public void setNamaBahan(String namaBahan) {
        if (namaBahan == null || namaBahan.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama bahan tidak boleh kosong.");
        }
        this.namaBahan = namaBahan.trim();
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        if (satuan == null || satuan.trim().isEmpty()) {
            throw new IllegalArgumentException("Satuan bahan tidak boleh kosong.");
        }
        String s = satuan.trim().toLowerCase();
        if (!s.equals("gram") && !s.equals("ml") && !s.equals("pcs")) {
            throw new IllegalArgumentException("Satuan harus gram, ml, atau pcs.");
        }
        this.satuan = s;
    }

    public double getStok() {
        return stok;
    }

    public void setStok(double stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok bahan tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public double getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(double stokMinimum) {
        if (stokMinimum < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif.");
        }
        this.stokMinimum = stokMinimum;
    }

    public double getHargaSatuan() {
        return hargaSatuan;
    }

    public void setHargaSatuan(double hargaSatuan) {
        if (hargaSatuan < 0) {
            throw new IllegalArgumentException("Harga satuan tidak boleh negatif.");
        }
        this.hargaSatuan = hargaSatuan;
    }

    public boolean isDiBawahMinimum() {
        return stok < stokMinimum;
    }

    @Override
    public String toString() {
        return kodeBahan + " - " + namaBahan + " (" + satuan + ")";
    }
}
