package kedaikopi.model;

import java.time.LocalDate;

/**
 * Model catatan stok opname (perbandingan stok fisik vs stok sistem).
 */
public class StokOpname {
    private int idOpname;
    private LocalDate tanggal;
    private int idBahan;
    private double stokSistem;
    private double stokFisik;
    private double selisih;
    private String keterangan;
    private int idPengguna;
    private String namaBahan;
    private String satuan;
    private String namaPengguna;

    public StokOpname() {
    }

    public int getIdOpname() {
        return idOpname;
    }

    public void setIdOpname(int idOpname) {
        if (idOpname < 0) {
            throw new IllegalArgumentException("ID opname tidak boleh negatif.");
        }
        this.idOpname = idOpname;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            throw new IllegalArgumentException("Tanggal stok opname wajib diisi.");
        }
        this.tanggal = tanggal;
    }

    public int getIdBahan() {
        return idBahan;
    }

    public void setIdBahan(int idBahan) {
        if (idBahan <= 0) {
            throw new IllegalArgumentException("Bahan wajib dipilih.");
        }
        this.idBahan = idBahan;
    }

    public double getStokSistem() {
        return stokSistem;
    }

    public void setStokSistem(double stokSistem) {
        if (stokSistem < 0) {
            throw new IllegalArgumentException("Stok sistem tidak boleh negatif.");
        }
        this.stokSistem = stokSistem;
    }

    public double getStokFisik() {
        return stokFisik;
    }

    public void setStokFisik(double stokFisik) {
        if (stokFisik < 0) {
            throw new IllegalArgumentException("Stok fisik tidak boleh negatif.");
        }
        this.stokFisik = stokFisik;
    }

    public double getSelisih() {
        return selisih;
    }

    public void setSelisih(double selisih) {
        this.selisih = selisih;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan == null ? "" : keterangan.trim();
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
