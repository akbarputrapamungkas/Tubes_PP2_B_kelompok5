package kedaikopi.model;

/**
 * Subclass Menu untuk kategori makanan.
 */
public class Makanan extends Menu implements Diskon {
    private String porsi;
    private boolean perluPemanasan;

    public Makanan() {
        super();
        this.porsi = "Reguler";
        this.perluPemanasan = false;
    }

    public Makanan(int idMenu, String kodeMenu, String namaMenu, double harga,
                   double persenDiskon, boolean tersedia, String porsi, boolean perluPemanasan) {
        super(idMenu, kodeMenu, namaMenu, harga, persenDiskon, tersedia);
        setPorsi(porsi);
        setPerluPemanasan(perluPemanasan);
    }

    public String getPorsi() {
        return porsi;
    }

    public void setPorsi(String porsi) {
        if (porsi == null || porsi.trim().isEmpty()) {
            this.porsi = "Reguler";
        } else {
            this.porsi = porsi.trim();
        }
    }

    public boolean isPerluPemanasan() {
        return perluPemanasan;
    }

    public void setPerluPemanasan(boolean perluPemanasan) {
        this.perluPemanasan = perluPemanasan;
    }

    @Override
    public double hitungDiskon(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        return subtotal * (getPersenDiskon() / 100.0);
    }

    @Override
    public double hitungHargaAkhir() {
        return getHarga() - hitungDiskon(getHarga());
    }

    @Override
    public String getInfoKategori() {
        return "MAKANAN";
    }
}
