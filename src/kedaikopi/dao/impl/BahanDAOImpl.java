package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kedaikopi.dao.BahanDAO;
import kedaikopi.model.Bahan;
import kedaikopi.util.DatabaseConnection;

public class BahanDAOImpl implements BahanDAO {

    private Bahan mapRow(ResultSet rs) throws SQLException {
        return new Bahan(
            rs.getInt("id_bahan"),
            rs.getString("kode_bahan"),
            rs.getString("nama_bahan"),
            rs.getString("satuan"),
            rs.getDouble("stok"),
            rs.getDouble("stok_minimum"),
            rs.getDouble("harga_satuan")
        );
    }

    @Override
    public List<Bahan> findAll() throws SQLException {
        return search("", false);
    }

    @Override
    public List<Bahan> search(String keyword, boolean hanyaDiBawahMinimum) throws SQLException {
        List<Bahan> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
            "SELECT id_bahan, kode_bahan, nama_bahan, satuan, stok, stok_minimum, harga_satuan "
          + "FROM bahan WHERE (kode_bahan LIKE ? OR nama_bahan LIKE ?)"
        );
        if (hanyaDiBawahMinimum) {
            sql.append(" AND stok < stok_minimum");
        }
        sql.append(" ORDER BY kode_bahan ASC");

        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public Bahan findById(int idBahan) throws SQLException {
        String sql = "SELECT id_bahan, kode_bahan, nama_bahan, satuan, stok, stok_minimum, harga_satuan "
                   + "FROM bahan WHERE id_bahan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBahan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean isKodeExists(String kodeBahan, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM bahan WHERE kode_bahan = ? AND id_bahan <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBahan.trim().toUpperCase());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    @Override
    public void insert(Bahan bahan) throws SQLException {
        String sql = "INSERT INTO bahan (kode_bahan, nama_bahan, satuan, stok, stok_minimum, harga_satuan) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bahan.getKodeBahan());
            ps.setString(2, bahan.getNamaBahan());
            ps.setString(3, bahan.getSatuan());
            ps.setDouble(4, bahan.getStok());
            ps.setDouble(5, bahan.getStokMinimum());
            ps.setDouble(6, bahan.getHargaSatuan());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Bahan bahan) throws SQLException {
        String sql = "UPDATE bahan SET kode_bahan = ?, nama_bahan = ?, satuan = ?, "
                   + "stok = ?, stok_minimum = ?, harga_satuan = ? WHERE id_bahan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, bahan.getKodeBahan());
            ps.setString(2, bahan.getNamaBahan());
            ps.setString(3, bahan.getSatuan());
            ps.setDouble(4, bahan.getStok());
            ps.setDouble(5, bahan.getStokMinimum());
            ps.setDouble(6, bahan.getHargaSatuan());
            ps.setInt(7, bahan.getIdBahan());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idBahan) throws SQLException {
        String sql = "DELETE FROM bahan WHERE id_bahan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBahan);
            ps.executeUpdate();
        }
    }
}
