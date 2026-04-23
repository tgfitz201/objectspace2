/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.util.ObjectPoolMinMax;
import com.objectspace.util.PropUtils;

/**
 * ConnectionPool - Manage SQLEngine connection pool.
 * <p>
 * In a Spring Boot environment, prefer injecting a {@link DataSource} directly
 * via {@link #ConnectionPool(DataSource)} rather than using JDBC properties.
 *
 * @author Tim Fitzgerald
 */
public class ConnectionPool extends ObjectPoolMinMax {

    private static final Logger log = LoggerFactory.getLogger(ConnectionPool.class);

    protected String dbUrl;
    protected String uname;
    protected String password;
    protected String driver;
    protected String catalog;

    /** Optional DataSource for Spring-managed connection pooling. */
    private DataSource dataSource;

    /**
     * Create a connection pool backed by a Spring-managed {@link DataSource}.
     * This is the preferred constructor for Spring Boot applications.
     */
    public ConnectionPool(DataSource dataSource) {
        this.dataSource = dataSource;
        // Pool sizing is handled by the DataSource (e.g. HikariCP)
        super.minObjects = 0;
        super.maxObjects = 0;
        super.increment = 0;
    }

    /**
     * Create a database connection pool from properties.
     *
     * @param props the database properties
     * @throws SQLException if initialization fails
     */
    public ConnectionPool(Properties props) throws SQLException {
        driver = props.getProperty("jdbc.driver");
        dbUrl = props.getProperty("jdbc.url");
        uname = props.getProperty("jdbc.user");
        password = props.getProperty("jdbc.password");
        catalog = props.getProperty("jdbc.catalog");

        super.minObjects = PropUtils.getint("jdbc.minConnections", 0, props);
        super.maxObjects = PropUtils.getint("jdbc.maxConnections", 0, props);
        super.increment = PropUtils.getint("jdbc.increment", 0, props);
        init();
    }

    /**
     * Create a database connection pool with explicit parameters.
     *
     * @throws SQLException if initialization fails
     */
    public ConnectionPool(String dbUrl, String uname, String password,
                          String driver, int minCon, int maxCon, int incr) throws SQLException {
        this.dbUrl = dbUrl;
        this.uname = uname;
        this.password = password;
        this.driver = driver;
        this.minObjects = minCon;
        this.maxObjects = maxCon;
        this.increment = incr;
        init();
    }

    public void init() throws SQLException {
        log.trace("ConnectionPool init");
        log.trace("URL: {}", dbUrl);
        log.trace("User: {}", uname);
        log.trace("Driver: {}", driver);
        log.trace("Catalog: {}", catalog);
        log.trace("MinConnections: {}", minObjects);
        log.trace("MaxConnections: {}", maxObjects);
        log.trace("Increment: {}", increment);

        this.waitForObjects = true;

        try {
            if (driver != null) {
                Class.forName(driver);
            }
            addObjects(minObjects);
        } catch (Exception e) {
            log.error("Exception in ConnectionPool init", e);
        }
        log.trace("ConnectionPool initialized");
        log.trace("Connections: {}", super.getPoolSize());
    }

    @Override
    protected Object createObject() {
        // If a DataSource is configured, delegate to it
        if (dataSource != null) {
            try {
                var c = dataSource.getConnection();
                log.trace("Created connection from DataSource: {}", c);
                return c;
            } catch (SQLException e) {
                log.error("ConnectionPool: failed to get connection from DataSource", e);
                return null;
            }
        }

        try {
            log.trace("Creating connection");
            if (driver != null) {
                Class.forName(driver);
            }
            var c = java.sql.DriverManager.getConnection(dbUrl, uname, password);
            if (catalog != null) {
                c.setCatalog(catalog);
            }
            c.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            log.trace("Created connection: {}", c);
            return c;
        } catch (Exception e) {
            log.error("ConnectionPool: connection creation failed", e);
        }
        return null;
    }

    @Override
    protected void cleanupObject(Object resource) {
        try {
            log.trace("ConnectionPool: cleaning up connection");
            ((Connection) resource).close();
        } catch (SQLException e) {
            log.error("ConnectionPool: cleanup failed", e);
        }
    }

    /**
     * Get a database connection out of the pool. Connection must be returned.
     *
     * @return Connection
     * @throws InterruptedException if the wait is interrupted
     */
    public Connection getConnection() throws InterruptedException {
        try {
            log.trace("ConnectionPool.getConnection: {} connections left", super.getAvailableObjects());
            return (Connection) super.getObject();
        } catch (Exception e) {
            log.error("ConnectionPool.getConnection failed", e);
            throw new InterruptedException("ConnectionPool.getConnection");
        }
    }

    /**
     * Release a database connection back to the pool.
     */
    public void releaseConnection(Connection con) {
        try {
            returnObject(con);
            log.trace("ConnectionPool.releaseConnection: {} connections left", super.getAvailableObjects());
        } catch (Exception e) {
            log.error("ConnectionPool.releaseConnection failed", e);
        }
    }

    @Override
    public void cleanup() {
        super.cleanup();
    }
}
