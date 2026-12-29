package kedaikopi.dao;

import java.sql.SQLException;
import java.util.List;
import kedaikopi.model.PembelianBahan;

public interface PembelianBahanDAO {
    List<PembelianBahan> findAll() throws SQLException;
    void simpanPembelian(PembelianBahan pembelian) throws SQLException;
}
