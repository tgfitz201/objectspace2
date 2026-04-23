/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.io.ByteArrayInputStream;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.StringTokenizer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.util.StringUtils;

/**
 * GenStatement - Generic statement to manage dynamic, prepared, and callable SQL statements.
 *
 * @author Tim Fitzgerald
 */
public class GenStatement {

    private static final Logger log = LoggerFactory.getLogger(GenStatement.class);

    protected boolean isCallable = false;
    protected boolean isPrepared = false;
    protected boolean isParsed = false;
    protected boolean isArgDependent = false;

    protected String name;
    protected String templateSql;
    protected String preSql;
    protected String preparedSql;
    protected int argc = 0;
    protected PreparedStatement aStmt = null;

    public GenStatement() {
    }

    public boolean isCallable() {
        return isCallable;
    }

    public boolean isPrepared() {
        return isPrepared;
    }

    public boolean isParsed() {
        return isParsed;
    }

    public boolean isArgDependent() {
        return isArgDependent;
    }

    public void genSlotsFromCount(int argCount) throws SQLException {
        var sb = new StringBuilder();
        for (var i = 0; i < argCount; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('?');
        }
        preparedSql = StringUtils.replace(preSql, "??", sb.toString());
    }

    public void preParse(Connection c, int n) throws SQLException {
        if (isArgDependent) {
            log.trace("NotPreParsable: {}", name);
            return;
        }

        log.trace("PreParsing: {}", name);
        for (var i = 0; i < n; i++) {
            var stmt = takeStmt(c);
            release(stmt);
        }
    }

    public synchronized PreparedStatement takeStmt(Connection c) throws SQLException {
        aStmt = parse(c);
        return aStmt;
    }

    public synchronized void release(PreparedStatement stmt) {
        try {
            stmt.close();
        } catch (Exception e) {
            log.error("GenStatement.release: {}", e.getMessage(), e);
        }
        log.trace("ReleaseStmt: {}{}", name, stmt);
    }

    public PreparedStatement parse(Connection c) throws SQLException {
        PreparedStatement stmt;
        if (isCallable) {
            stmt = c.prepareCall(preparedSql);
            log.trace("ParsedCallable: {}", preparedSql);
        } else {
            stmt = c.prepareStatement(preparedSql);
            log.trace("ParsedPrepared: {}", preparedSql);
        }
        isParsed = true;
        return stmt;
    }

    public int getArgCount(ArrayList<?> args, ArrayList<?> outArgs) {
        var argCount = 0;
        if (args != null) {
            argCount += args.size();
        }
        if (outArgs != null) {
            argCount += outArgs.size();
        }
        return argCount;
    }

    public CallableStatement getCallableStatement(Connection c, ArrayList<?> args,
                                                   ArrayList<?> outArgs) throws SQLException {
        PreparedStatement stmt;
        if (isParsed) {
            stmt = takeStmt(c);
            applyArgs(args, outArgs, stmt);
        } else {
            argc = getArgCount(args, outArgs);
            this.genSlotsFromCount(argc);
            stmt = takeStmt(c);
            applyArgs(args, outArgs, stmt);
        }
        return (CallableStatement) stmt;
    }

    public PreparedStatement getPreparedStatement(Connection c, ArrayList<?> args)
            throws SQLException {
        PreparedStatement stmt;
        if (isParsed) {
            stmt = takeStmt(c);
            applyArgs(args, null, stmt);
        } else {
            argc = getArgCount(args, null);
            this.genSlotsFromCount(argc);
            stmt = takeStmt(c);
            applyArgs(args, null, stmt);
        }
        return stmt;
    }

    /**
     * Apply arguments to a PreparedStatement. Call after setArgs and parseIfNecessary().
     */
    public void applyArgs(ArrayList<?> args, ArrayList<?> outArgs, PreparedStatement ps)
            throws SQLException {
        if (args != null) {
            var argCount = 1;
            for (var theArg : args) {
                log.trace("ApplyArg: {}", theArg);
                if (theArg == null) {
                    ps.setObject(argCount++, null);
                } else if (theArg instanceof String s) {
                    ps.setString(argCount++, s);
                } else if (theArg instanceof ByteArrayInputStream bais) {
                    ps.setBinaryStream(argCount++, bais, bais.available());
                } else {
                    ps.setObject(argCount++, theArg);
                }
            }
        } else {
            log.trace("ApplyArgs: NoArgs");
        }

        // Apply Output Params
        if (isCallable) {
            var cs = (CallableStatement) ps;
            var inputArgCount = args.size();
            var outputCount = inputArgCount;
            if (outArgs != null) {
                for (var next : outArgs) {
                    var nextInt = (Integer) next;
                    log.trace("ApplyOutputArg: {}", nextInt);
                    cs.registerOutParameter(++outputCount, nextInt);
                }
            }
        }
    }

    public void init(String aName, String sql) throws SQLException {
        name = aName;
        preSql = sql;
        if (preSql.lastIndexOf('}') > 0) {
            isCallable = true;
        }

        if (preSql.indexOf("??") >= 0) {
            isArgDependent = true;
        } else {
            var st = new StringTokenizer(sql, "?", true);
            var count = 0;
            while (st.hasMoreTokens()) {
                if (st.nextToken().equals("?")) {
                    count++;
                }
            }
            isPrepared = true;
            preparedSql = preSql;
        }
        log.trace("GenStatement: {}", preSql);
    }

    /**
     * Init Templated SQL.
     */
    public void init(String aName, String sql, ArrayList<String> replaceFields,
                     ArrayList<String> replaceValues) throws SQLException {
        templateSql = sql;
        if (replaceFields != null) {
            for (var i = 0; i < replaceFields.size(); i++) {
                preSql = StringUtils.replace(templateSql, replaceFields.get(i), replaceValues.get(i));
            }
        }
        init(aName, sql);
    }

    public String getSQL(ArrayList<?> args) {
        if (args == null) {
            return preparedSql;
        }

        var argCount = 0;
        var sb = new StringBuilder();
        var st = new StringTokenizer(preparedSql, "?", true);
        while (st.hasMoreTokens()) {
            var token = st.nextToken();
            if (token.equals("?")) {
                if (argCount < args.size()) {
                    var out = args.get(argCount++);
                    if (out instanceof String s) {
                        sb.append('\'').append(s).append('\'');
                    } else {
                        sb.append(String.valueOf(out));
                    }
                } else {
                    sb.append("OUT");
                }
            } else {
                sb.append(token);
            }
        }
        return sb.toString();
    }
}
