package kedaikopi.dao;

import java.sql.SQLException;
import java.util.List;
import kedaikopi.model.StokOpname;

public interface StokOpnameDAO {
    List<StokOpname> findAll() throws SQLException;
    void simpanOpname(StokOpname opname) throws SQLException;
}
