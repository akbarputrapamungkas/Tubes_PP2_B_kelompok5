package kedaikopi.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface LaporanDAO {
    List<Object[]> getLaporanPenjualan(LocalDate tglAwal, LocalDate tglAkhir, String kategori) throws SQLException;
    List<Object[]> getLaporanPemakaianBahan(LocalDate tglAwal, LocalDate tglAkhir) throws SQLException;
}
