package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import kedaikopi.dao.LaporanDAO;
import kedaikopi.util.DatabaseConnection;

public class LaporanDAOImpl implements LaporanDAO {

    @Override
    public List<Object[]> getLaporanPenjualan(LocalDate tglAwal, LocalDate tglAkhir, String kategori) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        boolean filterKategori = kategori != null && !kategori.trim().isEmpty()
            && !"SEMUA".equalsIgnoreCase(kategori.trim());

        StringBuilder sql = new StringBuilder(
            "SELECT DATE(p.tanggal) AS tgl, p.no_nota, m.nama_menu, m.kategori, "
          + "d.qty, d.harga_satuan, d.diskon_item, d.subtotal "
          + "FROM detail_penjualan d "
          + "JOIN penjualan p ON d.id_penjualan = p.id_penjualan "
          + "JOIN menu m ON d.id_menu = m.id_menu "
          + "WHERE DATE(p.tanggal) BETWEEN ? AND ?"
        );
        if (filterKategori) {
            sql.append(" AND m.kategori = ?");
        }
        sql.append(" ORDER BY p.tanggal ASC, p.no_nota ASC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setDate(1, Date.valueOf(tglAwal));
            ps.setDate(2, Date.valueOf(tglAkhir));
            if (filterKategori) {
                ps.setString(3, kategori.trim().toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                        rs.getDate("tgl").toString(),
                        rs.getString("no_nota"),
                        rs.getString("nama_menu"),
                        rs.getString("kategori"),
                        rs.getInt("qty"),
                        rs.getDouble("harga_satuan"),
                        rs.getDouble("diskon_item"),
                        rs.getDouble("subtotal")
                    });
                }
            }
        }
        return rows;
    }

    @Override
    public List<Object[]> getLaporanPemakaianBahan(LocalDate tglAwal, LocalDate tglAkhir) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT b.kode_bahan, b.nama_bahan, b.satuan, "
                   + "SUM(d.qty * r.jumlah_pakai) AS total_pakai, "
                   + "b.stok AS stok_sisa, b.stok_minimum "
                   + "FROM detail_penjualan d "
                   + "JOIN penjualan p ON d.id_penjualan = p.id_penjualan "
                   + "JOIN resep r ON d.id_menu = r.id_menu "
                   + "JOIN bahan b ON r.id_bahan = b.id_bahan "
                   + "WHERE DATE(p.tanggal) BETWEEN ? AND ? "
                   + "GROUP BY b.id_bahan, b.kode_bahan, b.nama_bahan, b.satuan, b.stok, b.stok_minimum "
                   + "ORDER BY b.kode_bahan ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tglAwal));
            ps.setDate(2, Date.valueOf(tglAkhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                        rs.getString("kode_bahan"),
                        rs.getString("nama_bahan"),
                        rs.getString("satuan"),
                        rs.getDouble("total_pakai"),
                        rs.getDouble("stok_sisa"),
                        rs.getDouble("stok_minimum")
                    });
                }
            }
        }
        return rows;
    }
}
