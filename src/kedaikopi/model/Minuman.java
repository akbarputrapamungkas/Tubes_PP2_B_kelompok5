package kedaikopi.model;

/**
 * Subclass Menu untuk kategori minuman.
 */
public class Minuman extends Menu implements Diskon {
    private String ukuranCup;
    private String pilihanSuhu;

    public Minuman() {
        super();
        this.ukuranCup = "Regular";
        this.pilihanSuhu = "Dingin";
    }

    public Minuman(int idMenu, String kodeMenu, String namaMenu, double harga,
                   double persenDiskon, boolean tersedia, String ukuranCup, String pilihanSuhu) {
        super(idMenu, kodeMenu, namaMenu, harga, persenDiskon, tersedia);
        setUkuranCup(ukuranCup);
        setPilihanSuhu(pilihanSuhu);
    }

    public String getUkuranCup() {
        return ukuranCup;
    }

    public void setUkuranCup(String ukuranCup) {
        if (ukuranCup == null || ukuranCup.trim().isEmpty()) {
            this.ukuranCup = "Regular";
        } else {
            this.ukuranCup = ukuranCup.trim();
        }
    }

    public String getPilihanSuhu() {
        return pilihanSuhu;
    }

    public void setPilihanSuhu(String pilihanSuhu) {
        if (pilihanSuhu == null || pilihanSuhu.trim().isEmpty()) {
            this.pilihanSuhu = "Dingin";
        } else {
            this.pilihanSuhu = pilihanSuhu.trim();
        }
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
        return "MINUMAN";
    }
}
