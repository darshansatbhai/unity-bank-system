package com.bank.util;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseBootstrapListener.java
 * Automatically initializes an empty cloud MySQL/MariaDB database (e.g. Railway / Render)
 * using the proven JDBC connection (MySQL Connector/J 8.3.0) — zero external CLI needed.
 *
 * Looks for SQL scripts in /opt/unity-sql/ (bundled inside the Docker image).
 * Completely safe & idempotent on already-initialized databases.
 */
@WebListener
public class DatabaseBootstrapListener implements ServletContextListener {

    private static final String SQL_DIR = "/opt/unity-sql";
    public static volatile String STATUS = "NOT_RUN";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        File dir = new File(SQL_DIR);
        if (!dir.isDirectory()) {
            STATUS = "SKIPPED_NO_SQL_DIR";
            return; // local dev outside Docker
        }

        STATUS = "CHECKING";
        System.out.println("[unity-db-bootstrap] Checking cloud database schema...");
        try (Connection con = waitForConnection()) {
            if (con == null) {
                STATUS = "ERR_NO_DB_CONNECTION";
                System.err.println("[unity-db-bootstrap] ERROR: Could not connect to database after retries.");
                return;
            }
            con.setAutoCommit(true);

            String step = "database.sql";
            try {
                if (!hasTable(con, "users")) {
                    STATUS = "RUNNING_" + step;
                    runSqlFile(con, new File(dir, step));
                }
                step = "database_unity_upgrade.sql";
                if (!hasColumn(con, "users", "customer_code") || !hasTable(con, "branches") || !hasTable(con, "legal_documents")) {
                    STATUS = "RUNNING_" + step;
                    runSqlFile(con, new File(dir, step));
                }
                step = "database_unity_seed_500.sql";
                if (countUsers(con) < 10) {
                    STATUS = "RUNNING_" + step;
                    runSqlFile(con, new File(dir, step));
                }
                step = "database_upi_prod_upgrade.sql";
                if (!hasTable(con, "upi_handles") || !hasTable(con, "billers")) {
                    STATUS = "RUNNING_" + step;
                    runSqlFile(con, new File(dir, step));
                }
            } catch (Exception stepErr) {
                STATUS = "ERR:" + step + ":" + safeMsg(stepErr.getMessage());
                System.err.println("[unity-db-bootstrap] " + STATUS);
                stepErr.printStackTrace();
                return;
            }

            int tables = countTables(con);
            int users = countUsers(con);
            int branches = countRows(con, "branches");
            STATUS = "OK:tables=" + tables + ",users=" + users + ",branches=" + branches
                    + ",upi=" + (hasTable(con, "upi_handles") ? "1" : "0");
            System.out.println("[unity-db-bootstrap] " + STATUS);
        } catch (Exception e) {
            STATUS = "ERR_OUTER:" + safeMsg(e.getMessage());
            System.err.println("[unity-db-bootstrap] FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String safeMsg(String m) {
        if (m == null) {
            return "unknown";
        }
        String s = m.replaceAll("[^A-Za-z0-9 _.:,;()'/-]", " ").trim();
        return s.length() > 140 ? s.substring(0, 140) : s;
    }

    private int countTables(Connection con) throws SQLException {
        int count = 0;
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SHOW TABLES")) {
            while (rs.next()) {
                count++;
            }
        }
        return count;
    }

    private int countRows(Connection con, String tableName) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM `" + tableName + "`")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Connection waitForConnection() {
        for (int i = 1; i <= 10; i++) {
            try {
                return DBConnection.getConnection();
            } catch (SQLException e) {
                System.out.println("[unity-db-bootstrap] Waiting for DB (" + i + "/10): " + e.getMessage());
                try {
                    Thread.sleep(2000L);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
    }

    private boolean hasTable(Connection con, String tableName) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SHOW TABLES LIKE '" + tableName + "'")) {
            return rs.next();
        }
    }

    private boolean hasColumn(Connection con, String tableName, String colName) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SHOW COLUMNS FROM `" + tableName + "` LIKE '" + colName + "'")) {
            return rs.next();
        }
    }

    private int countUsers(Connection con) throws SQLException {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private void runSqlFile(Connection con, File file) throws IOException, SQLException {
        if (!file.isFile()) {
            System.out.println("[unity-db-bootstrap] Missing script: " + file.getAbsolutePath());
            return;
        }
        System.out.println("[unity-db-bootstrap] Applying " + file.getName() + " ...");
        List<String> statements = parseSqlFile(file);
        int executed = 0;
        try (Statement st = con.createStatement()) {
            for (String sql : statements) {
                String trimmed = sql.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                try {
                    st.execute(trimmed);
                    executed++;
                } catch (SQLException e) {
                    // Ignore benign duplicate-column / already-exists errors on partial retries
                    int code = e.getErrorCode();
                    if (code == 1060 || code == 1061 || code == 1050 || code == 1062) {
                        System.out.println("[unity-db-bootstrap] Skipping existing schema object (" + code + ") in " + file.getName());
                    } else {
                        String preview = trimmed.length() > 140 ? trimmed.substring(0, 140) + "..." : trimmed;
                        System.err.println("[unity-db-bootstrap] SQL error (" + code + ") in " + file.getName()
                                + " on: " + preview + " -> " + e.getMessage());
                        throw e;
                    }
                }
            }
        }
        System.out.println("[unity-db-bootstrap] Finished " + file.getName() + " (" + executed + " statements).");
    }

    /**
     * DELIMITER-aware SQL parser handling `--` comments, `DELIMITER $$`,
     * single/double quoted strings with backslash & doubled-quote escapes,
     * and stripping hardcoded CREATE DATABASE / USE bank_management_system lines.
     */
    static List<String> parseSqlFile(File file) throws IOException {
        List<String> out = new ArrayList<String>();
        String delimiter = ";";
        StringBuilder buf = new StringBuilder();
        boolean inSingle = false;
        boolean inDouble = false;

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String t = line.trim();
                if (!inSingle && !inDouble) {
                    if (t.isEmpty() || t.startsWith("--") || t.startsWith("#")) {
                        continue;
                    }
                    String upper = t.toUpperCase();
                    if (upper.startsWith("DELIMITER ")) {
                        delimiter = t.substring(10).trim();
                        continue;
                    }
                    if (upper.startsWith("CREATE DATABASE IF NOT EXISTS BANK_MANAGEMENT_SYSTEM")
                            || upper.equals("CHARACTER SET UTF8MB4")
                            || upper.equals("COLLATE UTF8MB4_UNICODE_CI;")
                            || upper.equals("USE BANK_MANAGEMENT_SYSTEM;")) {
                        continue;
                    }
                }

                int i = 0;
                int len = line.length();
                while (i < len) {
                    char c = line.charAt(i);
                    if (inSingle) {
                        buf.append(c);
                        if (c == '\\' && i + 1 < len) {
                            buf.append(line.charAt(++i));
                        } else if (c == '\'') {
                            if (i + 1 < len && line.charAt(i + 1) == '\'') {
                                buf.append(line.charAt(++i));
                            } else {
                                inSingle = false;
                            }
                        }
                        i++;
                    } else if (inDouble) {
                        buf.append(c);
                        if (c == '\\' && i + 1 < len) {
                            buf.append(line.charAt(++i));
                        } else if (c == '"') {
                            if (i + 1 < len && line.charAt(i + 1) == '"') {
                                buf.append(line.charAt(++i));
                            } else {
                                inDouble = false;
                            }
                        }
                        i++;
                    } else {
                        if (c == '-' && i + 1 < len && line.charAt(i + 1) == '-'
                                && (i + 2 >= len || Character.isWhitespace(line.charAt(i + 2)))) {
                            break; // rest of line is comment
                        }
                        if (line.startsWith(delimiter, i)) {
                            String stmt = buf.toString().trim();
                            if (!stmt.isEmpty()) {
                                out.add(stmt);
                            }
                            buf.setLength(0);
                            i += delimiter.length();
                            continue;
                        }
                        if (c == '\'') {
                            inSingle = true;
                        } else if (c == '"') {
                            inDouble = true;
                        }
                        buf.append(c);
                        i++;
                    }
                }
                buf.append('\n');
            }
        }
        String tail = buf.toString().trim();
        if (!tail.isEmpty()) {
            out.add(tail);
        }
        return out;
    }
}
