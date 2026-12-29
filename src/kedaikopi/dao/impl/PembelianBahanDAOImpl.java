package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kedaikopi.dao.PembelianBahanDAO;
import kedaikopi.model.PembelianBahan;
import kedaikopi.util.DatabaseConnection;

public class PembelianBahanDAOImpl implements PembelianBahanDAO {

    @Override
    public List<PembelianBahan> findAll() throws SQLException {
        List<PembelianBahan> list = new ArrayList<>();
        String sql = "SELECT p.id_pembelian, p.tanggal, p.supplier, p.id_bahan, p.jumlah_beli, "
                   + "p.total_biaya, p.id_pengguna, b.nama_bahan, b.satuan, u.nama_lengkap "
                   + "FROM pembelian_bahan p "
                   + "JOIN bahan b ON p.id_bahan = b.id_bahan "
                   + "JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                   + "ORDER BY p.tanggal DESC, p.id_pembelian DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                PembelianBahan pb = new PembelianBahan();
                pb.setIdPembelian(rs.getInt("id_pembelian"));
                pb.setTanggal(rs.getDate("tanggal").toLocalDate());
                pb.setSupplier(rs.getString("supplier"));
                pb.setIdBahan(rs.getInt("id_bahan"));
                pb.setJumlahBeli(rs.getDouble("jumlah_beli"));
                pb.setTotalBiaya(rs.getDouble("total_biaya"));
                pb.setIdPengguna(rs.getInt("id_pengguna"));
                pb.setNamaBahan(rs.getString("nama_bahan"));
                pb.setSatuan(rs.getString("satuan"));
                pb.setNamaPengguna(rs.getString("nama_lengkap"));
                list.add(pb);
            }
        }
        return list;
    }

    @Override
    public void simpanPembelian(PembelianBahan pembelian) throws SQLException {
        String sqlInsert = "INSERT INTO pembelian_bahan "
                         + "(tanggal, supplier, id_bahan, jumlah_beli, total_biaya, id_pengguna) "
                         + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE bahan SET stok = stok + ? WHERE id_bahan = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setDate(1, Date.valueOf(pembelian.getTanggal()));
                ps.setString(2, pembelian.getSupplier());
                ps.setInt(3, pembelian.getIdBahan());
                ps.setDouble(4, pembelian.getJumlahBeli());
                ps.setDouble(5, pembelian.getTotalBiaya());
                ps.setInt(6, pembelian.getIdPengguna());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateStok)) {
                ps.setDouble(1, pembelian.getJumlahBeli());
                ps.setInt(2, pembelian.getIdBahan());
                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new SQLException("Bahan baku tidak ditemukan untuk penambahan stok.");
                }
            }

            conn.commit();
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}
