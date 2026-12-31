package lk.vexview.storage;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import lk.vexview.Main;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/**
 * MySQL-backed persistence for player potions and tags. Activated via
 * {@code dataconfig.yml} ({@code mysql.enable: true}).
 */
public final class Database {
    private static Connection connection;
    public static boolean enabled;
    private static String url;
    private static String username;
    private static String password;
    public static FileConfiguration config;

    private Database() {
    }

    public static void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static boolean connect() {
        if (!new File(Main.path, "dataconfig.yml").exists()) {
            Main.main.saveResource("dataconfig.yml", false);
        }
        config = YamlConfiguration.loadConfiguration(new File(Main.path, "dataconfig.yml"));
        if (config.getBoolean("mysql.enable")) {
            String host = config.getString("mysql.info.ip");
            int port = config.getInt("mysql.info.port");
            String database = config.getString("mysql.info.databasename");
            username = config.getString("mysql.info.username");
            password = config.getString("mysql.info.password");
            url = "jdbc:mysql://" + host + ":" + port + "/" + database + "?autoReconnect=true";
            try {
                connection = DriverManager.getConnection(url, username, password);
                try (PreparedStatement stmt = connection.prepareStatement(
                        "CREATE TABLE IF NOT EXISTS `vexview_potions` (`uuid` VARCHAR(100) NULL DEFAULT NULL,`potions` VARCHAR(10000) NULL DEFAULT NULL,PRIMARY KEY (`uuid`))")) {
                    stmt.executeUpdate();
                }
                try (PreparedStatement stmt = connection.prepareStatement(
                        "CREATE TABLE IF NOT EXISTS `vexview_tags` (`uuid` VARCHAR(100) NULL DEFAULT NULL,`tags` VARCHAR(10000) NULL DEFAULT NULL,PRIMARY KEY (`uuid`))")) {
                    stmt.executeUpdate();
                }
                enabled = true;
                return true;
            } catch (Exception e) {
                e.printStackTrace();
                enabled = false;
                return false;
            }
        }
        enabled = false;
        return false;
    }

    private static Connection getConnection() {
        try {
            if (connection != null && !connection.isValid(3)) {
                connection.close();
                connection = null;
            }
            if (connection == null) {
                connection = DriverManager.getConnection(url, username, password);
            }
            return connection;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void insert(String keyColumn, String keyValue, String valueColumn, String value, String table) {
        Connection conn = getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO `" + table + "` (`" + keyColumn + "`, `" + valueColumn + "`) VALUES (?, ?)")) {
            stmt.setString(1, keyValue);
            stmt.setString(2, value);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void delete(String keyColumn, String keyValue, String table) {
        Connection conn = getConnection();
        if (conn == null) {
            return;
        }
        try (PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM `" + table + "` WHERE `" + keyColumn + "` = ?")) {
            stmt.setString(1, keyValue);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static String select(String keyColumn, String keyValue, String valueColumn, String table) {
        Connection conn = getConnection();
        if (conn == null) {
            return null;
        }
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT * FROM `" + table + "` WHERE `" + keyColumn + "` = ?")) {
            stmt.setString(1, keyValue);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getString(valueColumn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
