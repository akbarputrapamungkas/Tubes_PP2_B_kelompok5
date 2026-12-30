package kedaikopi.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model header transaksi penjualan kasir.
 */
public class Penjualan {
    private int idPenjualan;
    private String noNota;
    private LocalDateTime tanggal;
    private double totalKotor;
    private double totalDiskon;
    private double totalBayar;
    private int idPengguna;
    private String namaPengguna;
    private List<DetailPenjualan> details = new ArrayList<>();

    public Penjualan() {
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

    public String getNoNota() {
        return noNota;
    }

    public void setNoNota(String noNota) {
        if (noNota == null || noNota.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor nota tidak boleh kosong.");
        }
        this.noNota = noNota.trim();
    }

    public LocalDateTime getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDateTime tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal transaksi wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public double getTotalKotor() {
        return totalKotor;
    }

    public void setTotalKotor(double totalKotor) {
        if (totalKotor < 0) {
            throw new IllegalArgumentException("Total kotor tidak boleh negatif.");
        }
        this.totalKotor = totalKotor;
    }

    public double getTotalDiskon() {
        return totalDiskon;
    }

    public void setTotalDiskon(double totalDiskon) {
        if (totalDiskon < 0) {
            throw new IllegalArgumentException("Total diskon tidak boleh negatif.");
        }
        this.totalDiskon = totalDiskon;
    }

    public double getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(double totalBayar) {
        if (totalBayar < 0) {
            throw new IllegalArgumentException("Total bayar tidak boleh negatif.");
        }
        this.totalBayar = totalBayar;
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

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public List<DetailPenjualan> getDetails() {
        return details;
    }

    public void setDetails(List<DetailPenjualan> details) {
        this.details = details == null ? new ArrayList<>() : details;
    }
}
