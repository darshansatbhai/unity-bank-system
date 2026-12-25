package com.bank.util;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * DBConnection.java
 * Lightweight zero-dependency JDBC connection pool for MySQL/MariaDB.
 * Callers keep using standard try-with-resources: closing a returned proxy
 * resets autoCommit and returns the physical socket to the pool instead of
 * opening a brand-new TCP + auth handshake on every single DAO query.
 */
public class DBConnection {

    private static final int MAX_IDLE_CONNECTIONS = 12;
    private static final BlockingQueue<Connection> POOL = new ArrayBlockingQueue<Connection>(MAX_IDLE_CONNECTIONS);

    private static String url;
    private static String username;
    private static String password;
    private static boolean settingsLoaded = false;

    // Reads db.properties only once (the first time a connection is needed)
    private static synchronized void loadSettings() throws SQLException {
        if (settingsLoaded) {
            return;
        }
        try (InputStream input = DBConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new SQLException("db.properties file not found in src/main/resources");
            }
            Properties props = new Properties();
            props.load(input);
            // Environment variables / JVM properties override local properties.
            // This keeps real database passwords out of source control.
            url = getSetting(props, "db.url", "bank.db.url", "BANK_DB_URL");
            username = getSetting(props, "db.username", "bank.db.username", "BANK_DB_USERNAME");
            password = getSetting(props, "db.password", "bank.db.password", "BANK_DB_PASSWORD");

            // Cloud PaaS convenience: support Railway/managed MySQL env vars if BANK_DB_* is unset
            String mysqlHost = System.getenv("MYSQLHOST");
            if (mysqlHost != null && !mysqlHost.isBlank()
                    && (System.getenv("BANK_DB_URL") == null || System.getenv("BANK_DB_URL").isBlank())) {
                String mysqlPort = envOrDefault("MYSQLPORT", "3306");
                String mysqlDb = envOrDefault("MYSQLDATABASE", "railway");
                url = "jdbc:mysql://" + mysqlHost.trim() + ":" + mysqlPort + "/" + mysqlDb
                        + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
                username = envOrDefault("MYSQLUSER", username);
                String mysqlPass = System.getenv("MYSQLPASSWORD");
                if (mysqlPass != null) {
                    password = mysqlPass;
                }
            }

            if (url == null || url.isBlank()) {
                throw new SQLException("Database URL is missing. Set BANK_DB_URL or db.url in db.properties.");
            }
            if (username == null || username.isBlank()) {
                throw new SQLException("Database username is missing. Set BANK_DB_USERNAME or db.username in db.properties.");
            }
            if (password == null) {
                password = ""; // Some local MySQL installations use an empty password.
            }

            // Loads the MySQL driver class
            Class.forName("com.mysql.cj.jdbc.Driver");
            settingsLoaded = true;

        } catch (IOException e) {
            throw new SQLException("Could not read db.properties", e);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Check pom.xml", e);
        }
    }


    // Reads a setting in this order: JVM property, environment variable, properties file.
    private static String getSetting(Properties props, String propertyKey,
                                     String systemProperty, String environmentVariable) {
        String value = System.getProperty(systemProperty);
        if (value == null || value.isBlank()) {
            value = System.getenv(environmentVariable);
        }
        if (value == null || value.isBlank()) {
            value = props.getProperty(propertyKey);
        }
        return value == null ? null : value.trim();
    }

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value.trim();
    }

    // Returns a pooled JDBC Connection wrapped in a proxy whose close() returns it to the pool
    public static Connection getConnection() throws SQLException {
        loadSettings();
        Connection raw = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            Connection pooled = POOL.poll();
            if (pooled == null) {
                break;
            }
            try {
                if (!pooled.isClosed() && pooled.isValid(1)) {
                    raw = pooled;
                    break;
                }
            } catch (SQLException ignored) {
                // fall through and close dead connection
            }
            closePhysicalQuietly(pooled);
        }
        if (raw == null) {
            raw = DriverManager.getConnection(url, username, password);
        }
        return wrapPooledConnection(raw);
    }

    private static Connection wrapPooledConnection(final Connection raw) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class },
                new InvocationHandler() {
                    private boolean closed = false;

                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        String name = method.getName();
                        if ("close".equals(name)) {
                            if (closed) {
                                return null;
                            }
                            closed = true;
                            try {
                                if (!raw.isClosed()) {
                                    if (!raw.getAutoCommit()) {
                                        try { raw.rollback(); } catch (SQLException ignored) {}
                                        raw.setAutoCommit(true);
                                    }
                                    if (POOL.offer(raw)) {
                                        return null;
                                    }
                                }
                            } catch (SQLException ignored) {
                                // discard broken connection
                            }
                            closePhysicalQuietly(raw);
                            return null;
                        }
                        if ("isClosed".equals(name)) {
                            return closed || raw.isClosed();
                        }
                        if ("equals".equals(name)) {
                            return proxy == args[0];
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("toString".equals(name)) {
                            return "PooledConnection(" + raw + ")";
                        }
                        if (closed) {
                            throw new SQLException("Connection is already closed.");
                        }
                        try {
                            return method.invoke(raw, args);
                        } catch (InvocationTargetException e) {
                            throw e.getCause();
                        }
                    }
                });
    }

    private static void closePhysicalQuietly(Connection raw) {
        if (raw != null) {
            try {
                raw.close();
            } catch (SQLException ignored) {
                // ignore
            }
        }
    }

    // Undo all changes of an unfinished JDBC transaction (used in transfer)
    public static void rollbackQuietly(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException e) {
                System.out.println("Rollback failed: " + e.getMessage());
            }
        }
    }

    // Close a connection that we opened manually (used in transfer)
    public static void closeQuietly(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException e) {
                System.out.println("Close failed: " + e.getMessage());
            }
        }
    }

    // Quick test: right-click > Run in IntelliJ to check your MySQL settings
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("Database connected successfully: " + con.getCatalog());
        } catch (SQLException e) {
            System.out.println("Connection FAILED: " + e.getMessage());
        }
    }
}
