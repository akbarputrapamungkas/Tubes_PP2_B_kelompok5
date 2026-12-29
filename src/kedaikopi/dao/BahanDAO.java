package kedaikopi.dao;

import java.sql.SQLException;
import java.util.List;
import kedaikopi.model.Bahan;

public interface BahanDAO {
    List<Bahan> findAll() throws SQLException;
    List<Bahan> search(String keyword, boolean hanyaDiBawahMinimum) throws SQLException;
    Bahan findById(int idBahan) throws SQLException;
    boolean isKodeExists(String kodeBahan, int excludeId) throws SQLException;
    void insert(Bahan bahan) throws SQLException;
    void update(Bahan bahan) throws SQLException;
    void delete(int idBahan) throws SQLException;
}
