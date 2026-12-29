package kedaikopi.dao;

import java.sql.SQLException;
import java.util.List;
import kedaikopi.model.Menu;

public interface MenuDAO {
    List<Menu> findAll() throws SQLException;
    List<Menu> search(String keyword, String kategori) throws SQLException;
    Menu findById(int idMenu) throws SQLException;
    boolean isKodeExists(String kodeMenu, int excludeId) throws SQLException;
    void insert(Menu menu) throws SQLException;
    void update(Menu menu) throws SQLException;
    void delete(int idMenu) throws SQLException;
}
