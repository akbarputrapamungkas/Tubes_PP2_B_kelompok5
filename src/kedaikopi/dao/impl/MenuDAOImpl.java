package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kedaikopi.dao.MenuDAO;
import kedaikopi.model.Makanan;
import kedaikopi.model.Menu;
import kedaikopi.model.Minuman;
import kedaikopi.util.DatabaseConnection;

public class MenuDAOImpl implements MenuDAO {

    private Menu mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_menu");
        String kode = rs.getString("kode_menu");
        String nama = rs.getString("nama_menu");
        String kategori = rs.getString("kategori");
        double harga = rs.getDouble("harga");
        double diskon = rs.getDouble("persen_diskon");
        boolean tersedia = rs.getBoolean("tersedia");

        if ("MINUMAN".equalsIgnoreCase(kategori)) {
            return new Minuman(id, kode, nama, harga, diskon, tersedia, "Regular", "Dingin");
        }
        return new Makanan(id, kode, nama, harga, diskon, tersedia, "Reguler", false);
    }

    @Override
    public List<Menu> findAll() throws SQLException {
        return search("", "SEMUA");
    }

    @Override
    public List<Menu> search(String keyword, String kategori) throws SQLException {
        List<Menu> list = new ArrayList<>();
        boolean filterKategori = kategori != null && !kategori.trim().isEmpty()
            && !"SEMUA".equalsIgnoreCase(kategori.trim());

        StringBuilder sql = new StringBuilder(
            "SELECT id_menu, kode_menu, nama_menu, kategori, harga, persen_diskon, tersedia "
          + "FROM menu WHERE (kode_menu LIKE ? OR nama_menu LIKE ?)"
        );
        if (filterKategori) {
            sql.append(" AND kategori = ?");
        }
        sql.append(" ORDER BY kode_menu ASC");

        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            if (filterKategori) {
                ps.setString(3, kategori.trim().toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public Menu findById(int idMenu) throws SQLException {
        String sql = "SELECT id_menu, kode_menu, nama_menu, kategori, harga, persen_diskon, tersedia "
                   + "FROM menu WHERE id_menu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMenu);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean isKodeExists(String kodeMenu, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM menu WHERE kode_menu = ? AND id_menu <> ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeMenu.trim().toUpperCase());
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
    public void insert(Menu menu) throws SQLException {
        String sql = "INSERT INTO menu (kode_menu, nama_menu, kategori, harga, persen_diskon, tersedia) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, menu.getKodeMenu());
            ps.setString(2, menu.getNamaMenu());
            ps.setString(3, menu.getInfoKategori());
            ps.setDouble(4, menu.getHarga());
            ps.setDouble(5, menu.getPersenDiskon());
            ps.setBoolean(6, menu.isTersedia());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Menu menu) throws SQLException {
        String sql = "UPDATE menu SET kode_menu = ?, nama_menu = ?, kategori = ?, "
                   + "harga = ?, persen_diskon = ?, tersedia = ? WHERE id_menu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, menu.getKodeMenu());
            ps.setString(2, menu.getNamaMenu());
            ps.setString(3, menu.getInfoKategori());
            ps.setDouble(4, menu.getHarga());
            ps.setDouble(5, menu.getPersenDiskon());
            ps.setBoolean(6, menu.isTersedia());
            ps.setInt(7, menu.getIdMenu());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idMenu) throws SQLException {
        String sql = "DELETE FROM menu WHERE id_menu = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idMenu);
            ps.executeUpdate();
        }
    }
}
