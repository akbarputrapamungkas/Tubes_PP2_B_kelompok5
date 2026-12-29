package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import kedaikopi.dao.StokOpnameDAO;
import kedaikopi.model.StokOpname;
import kedaikopi.util.DatabaseConnection;

public class StokOpnameDAOImpl implements StokOpnameDAO {

    @Override
    public List<StokOpname> findAll() throws SQLException {
        List<StokOpname> list = new ArrayList<>();
        String sql = "SELECT o.id_opname, o.tanggal, o.id_bahan, o.stok_sistem, o.stok_fisik, "
                   + "o.selisih, o.keterangan, o.id_pengguna, b.nama_bahan, b.satuan, u.nama_lengkap "
                   + "FROM stok_opname o "
                   + "JOIN bahan b ON o.id_bahan = b.id_bahan "
                   + "JOIN pengguna u ON o.id_pengguna = u.id_pengguna "
                   + "ORDER BY o.tanggal DESC, o.id_opname DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                StokOpname so = new StokOpname();
                so.setIdOpname(rs.getInt("id_opname"));
                so.setTanggal(rs.getDate("tanggal").toLocalDate());
                so.setIdBahan(rs.getInt("id_bahan"));
                so.setStokSistem(rs.getDouble("stok_sistem"));
                so.setStokFisik(rs.getDouble("stok_fisik"));
                so.setSelisih(rs.getDouble("selisih"));
                so.setKeterangan(rs.getString("keterangan"));
                so.setIdPengguna(rs.getInt("id_pengguna"));
                so.setNamaBahan(rs.getString("nama_bahan"));
                so.setSatuan(rs.getString("satuan"));
                so.setNamaPengguna(rs.getString("nama_lengkap"));
                list.add(so);
            }
        }
        return list;
    }

    @Override
    public void simpanOpname(StokOpname opname) throws SQLException {
        String sqlCekStok = "SELECT stok FROM bahan WHERE id_bahan = ? FOR UPDATE";
        String sqlInsert = "INSERT INTO stok_opname "
                         + "(tanggal, id_bahan, stok_sistem, stok_fisik, selisih, keterangan, id_pengguna) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE bahan SET stok = ? WHERE id_bahan = ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            double stokSistem;
            try (PreparedStatement ps = conn.prepareStatement(sqlCekStok)) {
                ps.setInt(1, opname.getIdBahan());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Bahan baku tidak ditemukan.");
                    }
                    stokSistem = rs.getDouble("stok");
                }
            }

            double selisih = opname.getStokFisik() - stokSistem;
            opname.setStokSistem(stokSistem);
            opname.setSelisih(selisih);

            try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                ps.setDate(1, Date.valueOf(opname.getTanggal()));
                ps.setInt(2, opname.getIdBahan());
                ps.setDouble(3, stokSistem);
                ps.setDouble(4, opname.getStokFisik());
                ps.setDouble(5, selisih);
                ps.setString(6, opname.getKeterangan());
                ps.setInt(7, opname.getIdPengguna());
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdateStok)) {
                ps.setDouble(1, opname.getStokFisik());
                ps.setInt(2, opname.getIdBahan());
                ps.executeUpdate();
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
