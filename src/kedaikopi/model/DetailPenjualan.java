package kedaikopi.model;

/**
 * Model detail item dalam transaksi penjualan kasir.
 */
public class DetailPenjualan {
    private int idDetail;
    private int idPenjualan;
    private int idMenu;
    private int qty;
    private double hargaSatuan;
    private double diskonItem;
    private double subtotal;
    private Menu menuObj;

    public DetailPenjualan() {
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        if (idDetail < 0) {
            throw new IllegalArgumentException("ID detail tidak boleh negatif.");
        }
        this.idDetail = idDetail;
    }

    public int getIdPenjualan() {
        return idPenjualan;
    }

    public void setIdPenjualan(int idPenjualan) {
        if (idPenjualan < 0) {
            throw new IllegalArgumentException("ID penjualan tidak boleh negatif.");
        }
        this.idPenjualan = idPenjualan;
    }

    public int getIdMenu() {
        return idMenu;
    }

    public void setIdMenu(int idMenu) {
        if (idMenu <= 0) {
            throw new IllegalArgumentException("Menu wajib dipilih.");
        }
        this.idMenu = idMenu;
    }

    public int getQty() {
        return qty;
    }

    public void setQty(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Jumlah (qty) harus lebih dari 0.");
        }
        this.qty = qty;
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

    public double getDiskonItem() {
        return diskonItem;
    }

    public void setDiskonItem(double diskonItem) {
        if (diskonItem < 0) {
            throw new IllegalArgumentException("Diskon item tidak boleh negatif.");
        }
        this.diskonItem = diskonItem;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("Subtotal tidak boleh negatif.");
        }
        this.subtotal = subtotal;
    }

    public Menu getMenuObj() {
        return menuObj;
    }

    public void setMenuObj(Menu menuObj) {
        this.menuObj = menuObj;
    }
}
