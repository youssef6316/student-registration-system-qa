package com.mysql.cj.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.logging.Logger;

/**
 * Test-only JDBC driver shim so production calls to
 * {@code Class.forName("com.mysql.cj.jdbc.Driver")} succeed against an
 * in-memory H2 database without modifying production source code.
 */
public class Driver implements java.sql.Driver {

    private static final org.h2.Driver H2_DRIVER = new org.h2.Driver();

    static {
        try {
            DriverManager.registerDriver(new Driver());
        } catch (SQLException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        if (acceptsURL(url)) {
            return H2_DRIVER.connect(url, info);
        }
        return null;
    }

    @Override
    public boolean acceptsURL(String url) throws SQLException {
        return url != null && url.startsWith("jdbc:h2:");
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
        return H2_DRIVER.getPropertyInfo(url, info);
    }

    @Override
    public int getMajorVersion() {
        return H2_DRIVER.getMajorVersion();
    }

    @Override
    public int getMinorVersion() {
        return H2_DRIVER.getMinorVersion();
    }

    @Override
    public boolean jdbcCompliant() {
        return H2_DRIVER.jdbcCompliant();
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return H2_DRIVER.getParentLogger();
    }
}
