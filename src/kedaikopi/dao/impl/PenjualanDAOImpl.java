package kedaikopi.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kedaikopi.dao.PenjualanDAO;
import kedaikopi.model.DetailPenjualan;
import kedaikopi.model.Penjualan;
import kedaikopi.util.DatabaseConnection;

public class PenjualanDAOImpl implements PenjualanDAO {

    @Override
    public String generateNoNota() throws SQLException {
        String prefix = "NOTA-" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "-";
        String sql = "SELECT COUNT(*) FROM penjualan WHERE no_nota LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int next = 1;
                if (rs.next()) {
                    next = rs.getInt(1) + 1;
                }
                return prefix + String.format("%03d", next);
            }
        }
    }

    @Override
    public void simpanTransaksi(Penjualan penjualan) throws SQLException {
        String sqlResep = "SELECT r.id_bahan, r.jumlah_pakai, b.nama_bahan, b.satuan, b.stok "
                        + "FROM resep r "
                        + "JOIN bahan b ON r.id_bahan = b.id_bahan "
                        + "WHERE r.id_menu = ?";
        String sqlInsertHeader = "INSERT INTO penjualan "
                               + "(no_nota, tanggal, total_kotor, total_diskon, total_bayar, id_pengguna) "
                               + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlInsertDetail = "INSERT INTO detail_penjualan "
                               + "(id_penjualan, id_menu, qty, harga_satuan, diskon_item, subtotal) "
                               + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE bahan SET stok = stok - ? WHERE id_bahan = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            // Hitung total kebutuhan bahan dari seluruh item keranjang berdasarkan resep x qty
            Map<Integer, Double> kebutuhanBahan = new HashMap<>();
            Map<Integer, String> infoBahan = new HashMap<>();
            Map<Integer, Double> stokTersedia = new HashMap<>();

            try (PreparedStatement psResep = conn.prepareStatement(sqlResep)) {
                for (DetailPenjualan detail : penjualan.getDetails()) {
                    psResep.setInt(1, detail.getIdMenu());
                    boolean punyaResep = false;
                    try (ResultSet rs = psResep.executeQuery()) {
                        while (rs.next()) {
                            punyaResep = true;
                            int idBahan = rs.getInt("id_bahan");
                            double jumlahPakai = rs.getDouble("jumlah_pakai");
                            String namaBahan = rs.getString("nama_bahan");
                            String satuan = rs.getString("satuan");
                            double stok = rs.getDouble("stok");

                            double totalButuh = kebutuhanBahan.getOrDefault(idBahan, 0.0)
                                + (jumlahPakai * detail.getQty());
                            kebutuhanBahan.put(idBahan, totalButuh);
                            infoBahan.put(idBahan, namaBahan + " (" + satuan + ")");
                            stokTersedia.put(idBahan, stok);
                        }
                    }
                    if (!punyaResep) {
                        throw new SQLException("Menu ID " + detail.getIdMenu()
                            + " belum memiliki komposisi resep. Lengkapi resep terlebih dahulu.");
                    }
                }
            }

            // Cek kecukupan stok seluruh bahan sebelum menyimpan transaksi
            for (Map.Entry<Integer, Double> entry : kebutuhanBahan.entrySet()) {
                int idBahan = entry.getKey();
                double butuh = entry.getValue();
                double ada = stokTersedia.getOrDefault(idBahan, 0.0);
                if (ada < butuh) {
                    throw new SQLException("Stok bahan tidak mencukupi untuk " + infoBahan.get(idBahan)
                        + ". Dibutuhkan: " + butuh + ", tersedia: " + ada + ". Transaksi dibatalkan.");
                }
            }

            // 1. Simpan header penjualan
            int idPenjualan;
            try (PreparedStatement psHeader = conn.prepareStatement(sqlInsertHeader, Statement.RETURN_GENERATED_KEYS)) {
                psHeader.setString(1, penjualan.getNoNota());
                psHeader.setTimestamp(2, Timestamp.valueOf(penjualan.getTanggal()));
                psHeader.setDouble(3, penjualan.getTotalKotor());
                psHeader.setDouble(4, penjualan.getTotalDiskon());
                psHeader.setDouble(5, penjualan.getTotalBayar());
                psHeader.setInt(6, penjualan.getIdPengguna());
                psHeader.executeUpdate();

                try (ResultSet keys = psHeader.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("Gagal memperoleh ID transaksi penjualan.");
                    }
                    idPenjualan = keys.getInt(1);
                }
            }

            // 2. Simpan detail_penjualan
            try (PreparedStatement psDetail = conn.prepareStatement(sqlInsertDetail)) {
                for (DetailPenjualan detail : penjualan.getDetails()) {
                    psDetail.setInt(1, idPenjualan);
                    psDetail.setInt(2, detail.getIdMenu());
                    psDetail.setInt(3, detail.getQty());
                    psDetail.setDouble(4, detail.getHargaSatuan());
                    psDetail.setDouble(5, detail.getDiskonItem());
                    psDetail.setDouble(6, detail.getSubtotal());
                    psDetail.addBatch();
                }
                psDetail.executeBatch();
            }

            // 3. Kurangi stok bahan sesuai resep x qty
            try (PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                for (Map.Entry<Integer, Double> entry : kebutuhanBahan.entrySet()) {
                    int idBahan = entry.getKey();
                    double butuh = entry.getValue();
                    psStok.setDouble(1, butuh);
                    psStok.setInt(2, idBahan);
                    psStok.setDouble(3, butuh);
                    int affected = psStok.executeUpdate();
                    if (affected == 0) {
                        throw new SQLException("Stok bahan berubah dan tidak mencukupi untuk "
                            + infoBahan.get(idBahan) + ". Transaksi di-rollback.");
                    }
                }
            }

            conn.commit();
            penjualan.setIdPenjualan(idPenjualan);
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

    @Override
    public List<Penjualan> searchByDateAndNota(LocalDate tglAwal, LocalDate tglAkhir, String noNota) throws SQLException {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT p.id_penjualan, p.no_nota, p.tanggal, p.total_kotor, "
                   + "p.total_diskon, p.total_bayar, p.id_pengguna, u.nama_lengkap "
                   + "FROM penjualan p "
                   + "JOIN pengguna u ON p.id_pengguna = u.id_pengguna "
                   + "WHERE DATE(p.tanggal) BETWEEN ? AND ? AND p.no_nota LIKE ? "
                   + "ORDER BY p.tanggal DESC, p.id_penjualan DESC";
        String pattern = "%" + (noNota == null ? "" : noNota.trim()) + "%";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(tglAwal));
            ps.setDate(2, java.sql.Date.valueOf(tglAkhir));
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Penjualan p = new Penjualan();
                    p.setIdPenjualan(rs.getInt("id_penjualan"));
                    p.setNoNota(rs.getString("no_nota"));
                    p.setTanggal(rs.getTimestamp("tanggal").toLocalDateTime());
                    p.setTotalKotor(rs.getDouble("total_kotor"));
                    p.setTotalDiskon(rs.getDouble("total_diskon"));
                    p.setTotalBayar(rs.getDouble("total_bayar"));
                    p.setIdPengguna(rs.getInt("id_pengguna"));
                    p.setNamaPengguna(rs.getString("nama_lengkap"));
                    list.add(p);
                }
            }
        }
        return list;
    }
}
