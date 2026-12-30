package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import kedaikopi.dao.PenggunaDAO;
import kedaikopi.model.Pengguna;
import kedaikopi.util.DatabaseConnection;

public class PenggunaDAOImpl implements PenggunaDAO {

    @Override
    public Pengguna login(String username, String passwordHash) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, role, aktif "
                   + "FROM pengguna WHERE username = ? AND password_hash = ? AND aktif = 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Pengguna(
                        rs.getInt("id_pengguna"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role"),
                        rs.getBoolean("aktif")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public boolean isUsernameExists(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
}
