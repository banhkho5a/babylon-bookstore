package com.babylon.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Single place that opens JDBC connections to MySQL.
 *
 * Settings are read in this order (first one found wins, per key):
 *   1. environment variables  BABYLON_DB_URL, BABYLON_DB_USER, BABYLON_DB_PASSWORD
 *   2. src/main/resources/db.properties  (git-ignored; copy db.properties.example)
 *
 * Usage in a DAO (always try-with-resources so the connection is closed):
 *
 *   try (Connection conn = Db.getConnection();
 *        PreparedStatement ps = conn.prepareStatement("SELECT ... WHERE id = ?")) {
 *       ps.setInt(1, id);
 *       try (ResultSet rs = ps.executeQuery()) { ... }
 *   }
 */
public final class Db {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/babylon"
            + "?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";

    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        Properties file = new Properties();
        try (InputStream in = Db.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                file.load(in);
            }
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Could not read db.properties: " + e.getMessage());
        }

        URL = pick("BABYLON_DB_URL", file.getProperty("db.url"), DEFAULT_URL);
        USER = pick("BABYLON_DB_USER", file.getProperty("db.user"), null);
        PASSWORD = pick("BABYLON_DB_PASSWORD", file.getProperty("db.password"), null);

        try {
            // Explicit load: inside Tomcat the driver in WEB-INF/lib is not always auto-registered.
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC driver not on classpath: " + DRIVER);
        }
    }

    private Db() {
    }

    /** Opens a new connection. Caller must close it (use try-with-resources). */
    public static Connection getConnection() throws SQLException {
        if (USER == null || PASSWORD == null) {
            throw new SQLException("Database user/password not configured. "
                    + "Copy src/main/resources/db.properties.example to db.properties "
                    + "or set BABYLON_DB_USER and BABYLON_DB_PASSWORD.");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** JDBC URL in use (no credentials), for the health page. */
    public static String url() {
        return URL;
    }

    private static String pick(String envName, String fileValue, String fallback) {
        String env = System.getenv(envName);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        if (fileValue != null && !fileValue.isBlank()) {
            return fileValue.trim();
        }
        return fallback;
    }
}
