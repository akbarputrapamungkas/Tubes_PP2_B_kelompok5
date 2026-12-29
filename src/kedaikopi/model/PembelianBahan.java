package kedaikopi.model;

import java.time.LocalDate;

/**
 * Model transaksi pembelian bahan baku (stok masuk).
 */
public class PembelianBahan {
    private int idPembelian;
    private LocalDate tanggal;
    private String supplier;
    private int idBahan;
    private double jumlahBeli;
    private double totalBiaya;
    private int idPengguna;
    private String namaBahan;
    private String satuan;
    private String namaPengguna;

    public PembelianBahan() {
    }

    public int getIdPembelian() {
        return idPembelian;
    }

    public void setIdPembelian(int idPembelian) {
        if (idPembelian < 0) {
            throw new IllegalArgumentException("ID pembelian tidak boleh negatif.");
        }
        this.idPembelian = idPembelian;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal pembelian wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public String getSupplier() {
        return supplier;
    }

    public void setSupplier(String supplier) {
        if (supplier == null || supplier.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama supplier tidak boleh kosong.");
        }
        this.supplier = supplier.trim();
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        if (idBahan <= 0) {
            throw new IllegalArgumentException("Bahan baku wajib dipilih.");
        }
        this.idBahan = idBahan;
    }

    public double getJumlahBeli() {
        return jumlahBeli;
    }

    public void setJumlahBeli(double jumlahBeli) {
        if (jumlahBeli <= 0) {
            throw new IllegalArgumentException("Jumlah beli harus lebih dari 0.");
        }
        this.jumlahBeli = jumlahBeli;
    }

    public double getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(double totalBiaya) {
        if (totalBiaya < 0) {
            throw new IllegalArgumentException("Total biaya tidak boleh negatif.");
        }
        this.totalBiaya = totalBiaya;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        if (idPengguna <= 0) {
            throw new IllegalArgumentException("ID pengguna tidak valid.");
        }
        this.idPengguna = idPengguna;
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

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }
}
