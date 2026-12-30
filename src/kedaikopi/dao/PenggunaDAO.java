package kedaikopi.dao;

import java.sql.SQLException;
import kedaikopi.model.Pengguna;

public interface PenggunaDAO {
    Pengguna login(String username, String passwordHash) throws SQLException;
    boolean isUsernameExists(String username) throws SQLException;
}
