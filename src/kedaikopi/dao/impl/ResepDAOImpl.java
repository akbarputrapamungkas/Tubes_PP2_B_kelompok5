package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kedaikopi.dao.ResepDAO;
import kedaikopi.model.Resep;
import kedaikopi.util.DatabaseConnection;

public class ResepDAOImpl implements ResepDAO {

    @Override
    public List<Resep> findByMenu(int idMenu) throws SQLException {
        List<Resep> list = new ArrayList<>();
        String sql = "SELECT r.id_resep, r.id_menu, r.id_bahan, r.jumlah_pakai, "
                   + "m.nama_menu, b.nama_bahan, b.satuan "
                   + "FROM resep r "
                   + "JOIN menu m ON r.id_menu = m.id_menu "
                   + "JOIN bahan b ON r.id_bahan = b.id_bahan "
                   + "WHERE r.id_menu = ? "
                   + "ORDER BY b.nama_bahan ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMenu);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Resep r = new Resep(
                        rs.getInt("id_resep"),
                        rs.getInt("id_menu"),
                        rs.getInt("id_bahan"),
                        rs.getDouble("jumlah_pakai")
                    );
                    r.setNamaMenu(rs.getString("nama_menu"));
                    r.setNamaBahan(rs.getString("nama_bahan"));
                    r.setSatuan(rs.getString("satuan"));
                    list.add(r);
                }
            }
        }
        return list;
    }

    @Override
    public boolean isKomposisiExists(int idMenu, int idBahan, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM resep WHERE id_menu = ? AND id_bahan = ? AND id_resep <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMenu);
            ps.setInt(2, idBahan);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    @Override
    public void insert(Resep resep) throws SQLException {
        String sql = "INSERT INTO resep (id_menu, id_bahan, jumlah_pakai) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resep.getIdMenu());
            ps.setInt(2, resep.getIdBahan());
            ps.setDouble(3, resep.getJumlahPakai());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Resep resep) throws SQLException {
        String sql = "UPDATE resep SET id_menu = ?, id_bahan = ?, jumlah_pakai = ? WHERE id_resep = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, resep.getIdMenu());
            ps.setInt(2, resep.getIdBahan());
            ps.setDouble(3, resep.getJumlahPakai());
            ps.setInt(4, resep.getIdResep());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idResep) throws SQLException {
        String sql = "DELETE FROM resep WHERE id_resep = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idResep);
            ps.executeUpdate();
        }
    }
}
