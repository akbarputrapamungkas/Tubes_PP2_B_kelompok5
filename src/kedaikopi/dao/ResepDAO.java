package kedaikopi.dao;

import java.sql.SQLException;
import java.util.List;
import kedaikopi.model.Resep;

public interface ResepDAO {
    List<Resep> findByMenu(int idMenu) throws SQLException;
    boolean isKomposisiExists(int idMenu, int idBahan, int excludeId) throws SQLException;
    void insert(Resep resep) throws SQLException;
    void update(Resep resep) throws SQLException;
    void delete(int idResep) throws SQLException;
}
