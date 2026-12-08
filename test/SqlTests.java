import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Checks for db/create_schema.sql, db/initialize_data.sql, and db/sample_queries.sql.
 * They are loaded into babylon_sql_test, not the babylon database the app uses.
 *
 * From the repo root: mvn -q test-compile exec:java
 *
 * babylon_app needs access to the test database. Once, as MySQL root:
 *
 *   CREATE DATABASE IF NOT EXISTS babylon_sql_test
 *     CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
 *   GRANT ALL PRIVILEGES ON babylon_sql_test.* TO 'babylon_app'@'localhost';
 *   FLUSH PRIVILEGES;
 */
public class SqlTests {

    private static final String DATABASE = "babylon_sql_test";
    private static final String PASSWORD_HASH = "$2a$10$I3P3o2Jnsb6UBuSi93lHNeXfOhaQGhwKaTwt23X9.QiVBbG2zPqm.";
    private static Connection conn;
    private static int passed;
    private static int failed;

    /** Opens babylon_sql_test and loads the schema and seed. Used by DaoTests too. */
    static Connection openSeededDatabase() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        conn = open(login(repoRoot()));
        prepareDatabase();
        Path root = repoRoot();
        runScript(root.resolve("db/create_schema.sql"));
        runScript(root.resolve("db/initialize_data.sql"));
        return conn;
    }

    public static void main(String[] args) throws Exception {
        conn = openSeededDatabase();
        Path root = repoRoot();
        try {
            Map<String, Integer> rowsBefore = new LinkedHashMap<>();
            for (String table : tableNames()) {
                int rows = count(quote(table));
                rowsBefore.put(table, rows);
                check(table + " has at least 20 rows", rows >= 20);
                check(table + " has no nulls", nullCount(table) == 0);
            }

            String hash = queryString("SELECT password_hash FROM `User` WHERE user_id = 1");
            check("Ava's password is bookstore1", BCrypt.checkpw("bookstore1", hash));

            expectReject("duplicate email is rejected", "INSERT INTO `User` (first_name, last_name, address, email_address, password_hash) " + "VALUES ('Ann', 'Lee', '1 Main St', 'ava.nguyen@example.com', '" + PASSWORD_HASH + "')");

            expectReject("second review of the same book is rejected", "INSERT INTO Review (book_id, user_id, rating, body_text, post_date) " + "VALUES (6, 1, 4, 'Again.', '2026-11-16')");

            expectReject("a rating of 0 is rejected", "INSERT INTO Review (book_id, user_id, rating, body_text, post_date) " + "VALUES (6, 2, 0, 'Nope.', '2026-11-16')");

            expectReject("arrival before the order date is rejected", "INSERT INTO Orders (user_id, order_date, arrival_date, status) " + "VALUES (1, '2026-11-01', '2026-10-31', 'Placed')");

            expectReject("a second cart row for the same book is rejected", "INSERT INTO CartItem (book_id, user_id, quantity) " + "VALUES (6, 1, 1)");

            try{
                runScript(root.resolve("db/sample_queries.sql"));
                check("db/sample_queries.sql runs without errors", true);
            }
            catch (SQLException e) {
                Statement rollback = conn.createStatement();
                rollback.execute("ROLLBACK");
                rollback.close();
                check("db/sample_queries.sql runs without errors", false);
                System.out.println("      " + e.getMessage());
            }

            int orchard = queryInt("SELECT COUNT(*) FROM Book WHERE title LIKE CONCAT('%', ?, '%')", "Orchard");
            check("search for Orchard finds 2 books", orchard == 2);

            for (String table : rowsBefore.keySet()) {
                int rows = count(quote(table));
                check(table + " still has " + rowsBefore.get(table) + " rows", rows == rowsBefore.get(table));
            }
            String status = queryString("SELECT status FROM Orders WHERE order_id = 1");
            check("order 1 is still Placed", status.equals("Placed"));
        }
        finally {
            conn.close();
        }

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        System.out.println("pass rate: " + passed + "/" + (passed + failed));
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void prepareDatabase() throws SQLException {
        Statement st = conn.createStatement();
        try {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE + " CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci");
        }
        catch (SQLException e) {
            throw new SQLException("Could not create " + DATABASE + ". " + e.getMessage(), e);
        }
        st.execute("USE " + DATABASE);
        st.close();
    }

    private static void runScript(Path path) throws Exception {
        String script = Files.readString(path);
        for (String statement : statements(script)) {
            String sql = statement.strip();
            if (sql.isEmpty()) {
                continue;
            }
            if (sql.regionMatches(true, 0, "USE ", 0, 4)) {
                sql = "USE " + DATABASE;
            }
            Statement st = conn.createStatement();
            try {
                boolean result = st.execute(sql);
                while (true) {
                    if (result) {
                        ResultSet rs = st.getResultSet();
                        while (rs.next()) {
                            // Scripts print rows when run from the mysql prompt.
                        }
                        rs.close();
                    }
                    result = st.getMoreResults();
                    if (!result && st.getUpdateCount() == -1) {
                        break;
                    }
                }
            }
            catch (SQLException e) {
                throw new SQLException(path.getFileName() + " failed: " + e.getMessage(), e);
            }
            finally {
                st.close();
            }
        }
    }

    // Split on semicolons, but keep semicolons that are inside a quoted string.
    private static List<String> statements(String script) {
        List<String> list = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            if (inString) {
                current.append(c);
                if (c == '\\' && i + 1 < script.length()) {
                    current.append(script.charAt(++i));
                }
                else if (c == '\'') {
                    if (i + 1 < script.length() && script.charAt(i + 1) == '\'') {
                        current.append(script.charAt(++i));
                    }
                    else {
                        inString = false;
                    }
                }
                continue;
            }
            if (c == '\'') {
                inString = true;
                current.append(c);
            }
            else if (c == '-' && i + 1 < script.length() && script.charAt(i + 1) == '-') {
                while (i < script.length() && script.charAt(i) != '\n') {
                    i++;
                }
            }
            else if (c == ';') {
                list.add(current.toString());
                current.setLength(0);
            }
            else {
                current.append(c);
            }
        }
        if (!current.toString().isBlank()) {
            list.add(current.toString());
        }
        return list;
    }

    private static void expectReject(String name, String sql) throws SQLException {
        Statement st = conn.createStatement();
        try {
            st.executeUpdate(sql);
            check(name, false);
        }
        catch (SQLException e) {
            check(name, true);
        }
        finally {
            st.close();
        }
    }

    private static void expectReject(String name, Path script) throws Exception {
        try {
            runScript(script);
            check(name, false);
        }
        catch (SQLException e) {
            Statement rollback = conn.createStatement();
            rollback.execute("ROLLBACK");
            rollback.close();
            check(name, true);
        }
    }

    private static List<String> tableNames() throws SQLException {
        List<String> names = new ArrayList<>();
        PreparedStatement ps = conn.prepareStatement("SELECT TABLE_NAME FROM information_schema.TABLES " + "WHERE TABLE_SCHEMA = ? AND TABLE_TYPE = 'BASE TABLE' " + "ORDER BY TABLE_NAME");
        ps.setString(1, DATABASE);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            names.add(rs.getString(1));
        }
        rs.close();
        ps.close();
        return names;
    }

    private static int nullCount(String table) throws SQLException {
        List<String> columns = new ArrayList<>();
        PreparedStatement ps = conn.prepareStatement("SELECT COLUMN_NAME FROM information_schema.COLUMNS " + "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?");
        ps.setString(1, DATABASE);
        ps.setString(2, table);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            columns.add(rs.getString(1));
        }
        rs.close();
        ps.close();

        int nulls = 0;
        for (String column : columns) {
            nulls += queryInt("SELECT COUNT(*) FROM " + quote(table) + " WHERE " + quote(column) + " IS NULL");
        }
        return nulls;
    }

    private static String quote(String name) {
        return "`" + name + "`";
    }

    private static int count(String table) throws SQLException {
        return queryInt("SELECT COUNT(*) FROM " + table);
    }

    private static int queryInt(String sql, Object... params) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        ResultSet rs = ps.executeQuery();
        rs.next();
        int value = rs.getInt(1);
        rs.close();
        ps.close();
        return value;
    }

    private static String queryString(String sql) throws SQLException {
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);
        String value = null;
        if (rs.next()) {
            value = rs.getString(1);
        }
        rs.close();
        st.close();
        return value;
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS  " + name);
        }
        else {
            failed++;
            System.out.println("FAIL  " + name);
        }
    }

    private static Path repoRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.exists(dir.resolve("db/create_schema.sql"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Run SqlTests from the babylon-bookstore repo.");
    }

    private static Properties login(Path root) throws Exception {
        Properties file = new Properties();
        Path local = root.resolve("src/main/resources/db.properties");
        Path example = root.resolve("src/main/resources/db.properties.example");
        Path source = example;
        if (Files.exists(local)) {
            source = local;
        }
        try (var in = Files.newInputStream(source)) {
            file.load(in);
        }

        String user = System.getenv("BABYLON_DB_USER");
        String password = System.getenv("BABYLON_DB_PASSWORD");
        String host = System.getenv("BABYLON_DB_HOST");
        if (user != null && !user.isBlank()) {
            file.setProperty("db.user", user);
        }
        if (password != null && !password.isBlank()) {
            file.setProperty("db.password", password);
        }
        if (host != null && !host.isBlank()) {
            file.setProperty("db.host", host);
        }
        return file;
    }

    private static Connection open(Properties login) throws SQLException {
        String host = login.getProperty("db.host", "localhost");
        String url = "jdbc:mysql://" + host + ":3306/" + "?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true";
        return DriverManager.getConnection(url, login.getProperty("db.user"), login.getProperty("db.password"));
    }
}