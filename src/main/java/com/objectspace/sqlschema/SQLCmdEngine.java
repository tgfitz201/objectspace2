/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.sqlengine.ArrayOfMaps;
import com.objectspace.sqlengine.MapOfArrays;
import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.util.PropUtils;
import com.objectspace.util.StringUtils;

/**
 * SQLCmdEngine - Map and Execute SQL Commands.
 *
 * @author Tim Fitzgerald
 */
public class SQLCmdEngine {

    private static final Logger log = LoggerFactory.getLogger(SQLCmdEngine.class);

    String name;
    Properties props;
    protected HashMap<String, GenStatement> statementMap = new HashMap<>();
    protected HashMap<String, SQLObjectMap> objectMap = new HashMap<>();
    protected HashMap<ResultSet, Statement> statementByResult = new HashMap<>();
    protected String cmdDir = null;

    public SQLCmdEngine() {
    }

    public void setName(String aName) {
        name = aName;
    }

    public Properties getProps() {
        return props;
    }

    public void setProps(Properties props) {
        this.props = props;
    }

    public String getName() {
        return name;
    }

    public void init() {
        props = PropUtils.getFromKey(getName());
        init(props);
    }

    public void init(Properties props) {
        cmdDir = props.getProperty("sqlCmdDir");
        var cmds = getCommands(cmdDir);
        if (cmds == null) {
            return;
        }

        for (var aCmd : cmds) {
            try {
                log.trace("Reading Command: {}", aCmd);
                if (aCmd != null) {
                    readCommand(aCmd);
                }
            } catch (Exception e) {
                log.error("Error Parsing Command: {}", aCmd, e);
            }
        }
    }

    public ArrayList<String> getCommands(String cmdDir) {
        var cmds = new ArrayList<String>();
        var commandDir = new File(cmdDir);
        var files = commandDir.list();
        if (files == null) {
            return null;
        }

        for (var aFile : files) {
            if (aFile == null) {
                continue;
            }
            if (aFile.indexOf('.') == -1) {
                continue;
            }
            if (StringUtils.hasAtEnd(aFile, ".sql")) {
                var aCmd = StringUtils.removeAtEnd(aFile, ".sql");
                if (aCmd != null) {
                    log.trace("SQL: {}", aCmd);
                    cmds.add(aCmd);
                }
            }
        }
        return cmds;
    }

    public void addCommand(String commandName, String sql)
            throws IOException, SQLException {
        log.trace("addCommand: {}:{}", commandName, sql);
        var c = SQLEngine.get(getName()).getSession(true);
        var gs = new GenStatement();
        gs.init(commandName, sql);
        gs.preParse(c, 1);
        statementMap.put(commandName, gs);
    }

    public void readCommand(String name) throws IOException, SQLException {
        var c = SQLEngine.get(getName()).getSession(true);
        var file = new File(cmdDir, name + ".sql");
        log.trace("parsing {}", file.getAbsolutePath());

        var sql = Files.readString(file.toPath()).lines()
                .map(String::trim)
                .reduce((a, b) -> a + " " + b)
                .orElse("");

        var gs = new GenStatement();
        gs.init(name, sql);
        gs.preParse(c, 1);
        statementMap.put(name, gs);
    }

    public ArrayOfMaps read(String command, ArrayList<?> args) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(true);
        var gs = this.getGenStatement(c, command);
        var ps = gs.getPreparedStatement(c, args);
        log.trace("read: {}", gs.getSQL(args));

        try (var rs = ps.executeQuery()) {
            return SQLObjectMap.buildArrayOfMaps(rs);
        } finally {
            gs.release(ps);
        }
    }

    public MapOfArrays readMOA(String command, Collection<?> args) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(true);
        var gs = this.getGenStatement(c, command);
        var ps = gs.getPreparedStatement(c, (ArrayList<?>) args);
        log.trace("read: {}", gs.getSQL((ArrayList<?>) args));

        try (var rs = ps.executeQuery()) {
            return new MapOfArrays(rs);
        } finally {
            gs.release(ps);
        }
    }

    public ArrayOfMaps readBatch(String command, Collection<?> args,
                                  int batchSize, int batchNum) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(true);
        var gs = this.getGenStatement(c, command);
        var ps = gs.getPreparedStatement(c, (ArrayList<?>) args);
        log.trace("readBatch: {}", gs.getSQL((ArrayList<?>) args));

        try (var rs = ps.executeQuery()) {
            if (!advanceBatch(rs, batchSize, batchNum)) {
                return new ArrayOfMaps();
            }
            return SQLObjectMap.buildArrayOfMaps(rs, batchSize);
        } finally {
            gs.release(ps);
        }
    }

    public void write(String command, ArrayList<?> args) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(false);
        var gs = this.getGenStatement(c, command);
        var ps = gs.getPreparedStatement(c, args);
        log.trace("write: {}", gs.getSQL(args));
        try {
            ps.executeUpdate();
        } finally {
            gs.release(ps);
        }
    }

    public ArrayList<Object> writeCallable(String command,
                                            ArrayList<?> inputArgs, ArrayList<?> outputArgs) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(false);
        var gs = this.getGenStatement(c, command);
        var cs = gs.getCallableStatement(c, inputArgs, outputArgs);
        log.trace("write: {}", gs.getSQL(inputArgs));
        cs.executeUpdate();
        var results = new ArrayList<>();
        var start = inputArgs.size();
        for (var i = 1; i <= outputArgs.size(); i++) {
            results.add(cs.getObject(start + i));
        }
        gs.release(cs);
        return results;
    }

    /**
     * Execute dynamic SQL and return a ResultSet.
     * Caller must call {@link #closeStatement(ResultSet)} to free the Statement and ResultSet.
     */
    public ResultSet doSqlRS(String sql, boolean isRead) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(isRead);
        log.trace("doSql: {}", sql);
        var s = c.createStatement();
        s.execute(sql);
        var rs = s.getResultSet();
        this.openStatement(rs, s);
        return rs;
    }

    /**
     * Execute a SQL command and return a ResultSet.
     * Caller must call {@link #closeStatement(ResultSet)} to free the PreparedStatement and ResultSet.
     */
    public ResultSet doCommandRS(String command,
                                  ArrayList<?> args, boolean isRead) throws SQLException {
        var c = SQLEngine.get(getName()).getSession(isRead);
        var gs = this.getGenStatement(c, command);
        log.trace("executeQuery: {}", gs.getSQL(args));
        var ps = gs.getPreparedStatement(c, args);
        var rs = ps.executeQuery();
        openStatement(rs, ps);
        return rs;
    }

    public GenStatement getGenStatement(Connection c, String name) {
        var gs = statementMap.get(name);
        if (gs == null) {
            try {
                this.readCommand(name);
                gs = statementMap.get(name);
            } catch (Exception e) {
                throw new RuntimeException("getGenStatement (Could Not Parse Command): " + name, e);
            }
        }
        return gs;
    }

    public boolean advanceBatch(ResultSet rs, int batchSize, int batchNum)
            throws SQLException {
        if (batchSize == 0) {
            return true;
        }
        for (var i = 0; i < batchNum * batchSize; i++) {
            if (!rs.next()) {
                return false;
            }
        }
        return true;
    }

    public void openStatement(ResultSet rs, Statement aStmt) {
        statementByResult.put(rs, aStmt);
    }

    public void closeStatement(ResultSet rs) {
        try {
            var aStmt = statementByResult.remove(rs);
            if (aStmt != null) {
                aStmt.close();
            }
            if (rs != null) {
                rs.close();
            }
        } catch (Exception e) {
            log.error("SQLCmdEngine.close failed", e);
        }
    }
}
