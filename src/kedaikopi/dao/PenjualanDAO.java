package kedaikopi.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import kedaikopi.model.Penjualan;

public interface PenjualanDAO {
    String generateNoNota() throws SQLException;
    void simpanTransaksi(Penjualan penjualan) throws SQLException;
    List<Penjualan> searchByDateAndNota(LocalDate tglAwal, LocalDate tglAkhir, String noNota) throws SQLException;
}
