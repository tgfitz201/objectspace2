/** Copyright Infoworks, Tim Fitzgerald 1999, 2000 All Rights Reserved, See License. */

package com.objectspace.sqlengine;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.sqlschema.SQLSession;
import com.objectspace.util.GenException;

/**
 * SQLEngine
 * <p/>
 * Main Class for using command based SQL in Java
 *
 * @author Tim Fitzgerald
 */
public class SQLEngine extends SQLSession {

    private static final Logger log = LoggerFactory.getLogger(SQLEngine.class);

    private static final ConcurrentHashMap<String, SQLEngine> engines = new ConcurrentHashMap<>();

    public static SQLEngine get(String name) {
        return engines.computeIfAbsent(name, key -> {
            var se = new SQLEngine();
            se.setName(key);
            se.init();
            return se;
        });
    }

    public SQLEngine() {
    }

    public TransactionManager getTransactionMgr() {
        return new TransactionManager(this);
    }

    /**
     * Return a Collection of Maps from the Database
     */
    public ArrayOfMaps read(String command, ArrayList<Object> args) {
        try {
            return getCmdEngine().read(command, args);
        } catch (Exception e) {
            log.error("SQLEngine.read failed for command: {}", command, e);
            throw new GenException("SQLEngine.read", e);
        }
    }

    /**
     * Return a Collection of Maps from the Database
     */
    public ArrayOfMaps read(String command, Object[] args) {
        return read(command, new ArrayList<>(Arrays.asList(args)));
    }

    /**
     * Return a Map of Arrays from the Database
     */
    public MapOfArrays readMOA(String command, ArrayList<Object> args) {
        try {
            return getCmdEngine().readMOA(command, args);
        } catch (Exception e) {
            log.error("SQLEngine.readMOA failed for command: {}", command, e);
            throw new GenException("SQLEngine.read", e);
        }
    }

    /**
     * Return a Map of Arrays from the Database
     */
    public MapOfArrays readMOA(String command, Object[] args) {
        return readMOA(command, new ArrayList<>(Arrays.asList(args)));
    }

    /**
     * Return a Collection of Maps from the Database with batch support
     */
    public ArrayOfMaps readBatch(String command, ArrayList<Object> args, int batchSize, int batchNum) {
        try {
            return getCmdEngine().readBatch(command, args, batchSize, batchNum);
        } catch (Exception e) {
            log.error("SQLEngine.readBatch failed for command: {}", command, e);
            throw new GenException("SQLEngine.read", e);
        }
    }

    /**
     * Execute an Update command
     */
    public void write(String command, ArrayList<Object> args) {
        try {
            getCmdEngine().write(command, args);
        } catch (Exception e) {
            log.error("SQLEngine.write failed for command: {}", command, e);
            throw new GenException("SQLEngine.write", e);
        }
    }

    /**
     * Execute an Update command
     */
    public void write(String command, Object[] args) {
        write(command, new ArrayList<>(Arrays.asList(args)));
    }

    /**
     * Update the Database with callable statement
     */
    public Collection<Object> write(String command, ArrayList<Object> args, ArrayList<Object> outputArgs) {
        try {
            return getCmdEngine().writeCallable(command, args, outputArgs);
        } catch (Exception e) {
            log.error("SQLEngine.write (callable) failed for command: {}", command, e);
            throw new GenException("SQLEngine.write", e);
        }
    }

    /**
     * Dynamic Read SQL (do not update the Database)
     */
    public ResultSet readSql(String sql) {
        ResultSet results = null;
        try {
            results = getCmdEngine().doSqlRS(sql, true);
        } catch (Exception e) {
            closeQuietly(results);
            log.error("SQLEngine.readSql failed", e);
            throw new GenException("SQLEngine.readSql", e);
        }
        return results;
    }

    /**
     * Dynamic Write SQL (Update the Database)
     */
    public ResultSet writeSql(String sql) {
        ResultSet results = null;
        try {
            results = getCmdEngine().doSqlRS(sql, false);
        } catch (Exception e) {
            closeQuietly(results);
            log.error("SQLEngine.writeSql failed", e);
            throw new GenException("SQLEngine.writeSql", e);
        }
        return results;
    }

    /**
     * Read SQL with batch support
     */
    public ResultSet readSQLBatch(String sql, int batchNum, int batchSize) {
        ResultSet results = null;
        try {
            results = getCmdEngine().doSqlRS(sql, true);
            if (!getCmdEngine().advanceBatch(results, batchSize, batchNum)) {
                results = null;
            }
        } catch (Exception e) {
            closeQuietly(results);
            log.error("SQLEngine.readSQLBatch failed", e);
            throw new GenException("SQLEngine.update", e);
        }
        return results;
    }

    public void addCommand(String cmndName, String cmndSql) {
        try {
            getCmdEngine().addCommand(cmndName, cmndSql);
        } catch (Exception e) {
            log.error("SQLEngine.addCommand failed for: {}", cmndName, e);
            throw new GenException("SQLEngine.addCommand", e);
        }
    }

    /**
     * Return a ResultSet from the Database given a command
     */
    public ResultSet readCommandRS(String command, ArrayList<Object> args) {
        try {
            return getCmdEngine().doCommandRS(command, args, true);
        } catch (Exception e) {
            log.error("SQLEngine.readCommandRS failed for command: {}", command, e);
            throw new GenException("SQLEngine.readResult", e);
        }
    }

    public void close(ResultSet rs) {
        getCmdEngine().closeStatement(rs);
    }

    private void closeQuietly(ResultSet rs) {
        if (rs != null) {
            try {
                close(rs);
            } catch (Exception suppressed) {
                log.debug("Failed to close ResultSet during error handling", suppressed);
            }
        }
    }
}
