package kedaikopi.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Mengelola koneksi JDBC ke MySQL berdasarkan file konfigurasi config/db.properties.
 */
public final class DatabaseConnection {
    private static final String CONFIG_PATH = "config/db.properties";
    private static Properties properties;

    private DatabaseConnection() {
    }

    private static synchronized Properties loadProperties() throws SQLException {
        if (properties != null) {
            return properties;
        }
        Path path = Paths.get(CONFIG_PATH);
        if (!Files.exists(path)) {
            throw new SQLException(
                "File konfigurasi " + CONFIG_PATH + " tidak ditemukan. "
                + "Salin config/db.properties.example menjadi config/db.properties terlebih dahulu."
            );
        }
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(path.toFile())) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Gagal membaca file konfigurasi " + CONFIG_PATH + ": " + e.getMessage(), e);
        }
        properties = props;
        return properties;
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password", "");

        if (url == null || url.trim().isEmpty() || user == null || user.trim().isEmpty()) {
            throw new SQLException("Properti db.url atau db.user pada " + CONFIG_PATH + " belum diisi.");
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL Connector/J tidak ditemukan di classpath.", e);
        }

        return DriverManager.getConnection(url.trim(), user.trim(), password);
    }
}
