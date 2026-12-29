package kedaikopi.model;

/**
 * Kelas abstrak induk untuk seluruh menu kedai kopi (Minuman dan Makanan).
 */
public abstract class Menu {
    private int idMenu;
    private String kodeMenu;
    private String namaMenu;
    private double harga;
    private double persenDiskon;
    private boolean tersedia;

    public Menu() {
        this.tersedia = true;
    }

    public Menu(int idMenu, String kodeMenu, String namaMenu, double harga, double persenDiskon, boolean tersedia) {
        setIdMenu(idMenu);
        setKodeMenu(kodeMenu);
        setNamaMenu(namaMenu);
        setHarga(harga);
        setPersenDiskon(persenDiskon);
        setTersedia(tersedia);
    }

    public abstract double hitungHargaAkhir();

    public abstract String getInfoKategori();

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        if (idMenu < 0) {
            throw new IllegalArgumentException("ID menu tidak boleh negatif.");
        }
        this.idMenu = idMenu;
    }

    public String getKodeMenu() {
        return kodeMenu;
    }

    public void setKodeMenu(String kodeMenu) {
        if (kodeMenu == null || kodeMenu.trim().isEmpty()) {
            throw new IllegalArgumentException("Kode menu tidak boleh kosong.");
        }
        this.kodeMenu = kodeMenu.trim().toUpperCase();
    }

    public String getNamaMenu() {
        return namaMenu;
    }

    public void setNamaMenu(String namaMenu) {
        if (namaMenu == null || namaMenu.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong.");
        }
        this.namaMenu = namaMenu.trim();
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        if (harga < 0) {
            throw new IllegalArgumentException("Harga menu tidak boleh negatif.");
        }
        this.harga = harga;
    }

    public double getPersenDiskon() {
        return persenDiskon;
    }

    public void setPersenDiskon(double persenDiskon) {
        if (persenDiskon < 0 || persenDiskon > 100) {
            throw new IllegalArgumentException("Persen diskon harus berada di antara 0 sampai 100.");
        }
        this.persenDiskon = persenDiskon;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    @Override
    public String toString() {
        return kodeMenu + " - " + namaMenu + " (" + getInfoKategori() + ")";
    }
}
