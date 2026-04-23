/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.util.GenException;
import com.objectspace.util.PropUtils;

class TxnInfo {
    TxnInfo(Connection c) {
        con = c;
    }

    boolean isRead = true;
    Connection con;
}

/**
 * SQLSession - Maps a Session to a thread for connection and transaction management.
 *
 * @author Tim Fitzgerald
 */
public class SQLSession {

    private static final Logger log = LoggerFactory.getLogger(SQLSession.class);

    String name;
    boolean autoCommit = false;
    boolean isInitialized = false;
    Properties props = null;
    HashMap<Thread, TxnInfo> sessionMap = new HashMap<>();
    HashMap<Thread, ArrayList<Object>> sessionWriteSet = new HashMap<>();
    SQLCmdEngine cmdEngine = new SQLCmdEngine();
    ConnectionPool connectionPool = null;

    /** Optional DataSource for Spring-managed pooling. */
    private DataSource dataSource;

    public void setDataSource(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public synchronized void initPool(Properties props) {
        try {
            if (dataSource != null) {
                connectionPool = new ConnectionPool(dataSource);
            } else {
                connectionPool = new ConnectionPool(props);
            }
            setIsInitialized(true);
        } catch (Exception e) {
            log.error("SQLSession.init failed", e);
        }
    }

    public synchronized void init(Properties aProps) {
        try {
            if (dataSource != null) {
                connectionPool = new ConnectionPool(dataSource);
            } else {
                connectionPool = new ConnectionPool(aProps);
            }
            var c = connectionPool.getConnection();
            connectionPool.releaseConnection(c);
            setIsInitialized(true);
            props = aProps;

            this.beginReadTxn();
            cmdEngine.setName(getName());
            cmdEngine.init();
            this.commit();
        } catch (Exception e) {
            log.error("SQLSession.init failed", e);
        }
    }

    public void init() {
        try {
            props = PropUtils.getFromKey(getName());
            init(props);
        } catch (Exception e) {
            log.error("Could not parse {}", getName(), e);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String aName) {
        name = aName;
    }

    public void setAutoCommit(boolean value) {
        autoCommit = value;
    }

    public boolean getAutoCommit() {
        return autoCommit;
    }

    public void setIsInitialized(boolean val) {
        isInitialized = val;
    }

    public boolean getIsInitialized() {
        return isInitialized;
    }

    public Properties getProps() {
        return props;
    }

    public void setProps(Properties val) {
        props = val;
    }

    public SQLCmdEngine getCmdEngine() {
        return cmdEngine;
    }

    public void setCmdEngine(SQLCmdEngine cmdEngine) {
        this.cmdEngine = cmdEngine;
    }

    public void checkIfInSession() {
        if (!getIsInitialized()) {
            return;
        }

        try {
            var tCurr = Thread.currentThread();
            var ti = sessionMap.get(tCurr);
            if (ti != null) {
                throw new GenException("Non Null TxnInfo");
            }
        } catch (Exception e) {
            log.error("SQLSession.checkIfInSession failed", e);
            throw new GenException("SQLSession.checkIfInSession", e);
        }
    }

    public Connection getConnection() {
        if (!getIsInitialized()) {
            return null;
        }

        try {
            var tCurr = Thread.currentThread();
            var ti = sessionMap.get(tCurr);
            if (ti != null) {
                return ti.con;
            }
        } catch (Exception e) {
            log.error("SQLSession.getSessionConnection failed", e);
            throw new GenException("SQLSession.getSessionConnection", e);
        }
        return null;
    }

    public void removeSessionWriteSet() {
        try {
            if (!getIsInitialized()) {
                return;
            }
            var tCurr = Thread.currentThread();
            sessionWriteSet.remove(tCurr);
        } catch (Exception e) {
            log.error("SQLSession.removeSessionWriteSet failed", e);
            throw new GenException("SQLSession.removeSessionWriteSet", e);
        }
    }

    public ArrayList<Object> getSessionWriteSet() {
        if (!getIsInitialized()) {
            return null;
        }
        try {
            var tCurr = Thread.currentThread();
            var aSet = sessionWriteSet.get(tCurr);
            if (aSet == null) {
                aSet = new ArrayList<>();
                sessionWriteSet.put(tCurr, aSet);
            }
            return aSet;
        } catch (Exception e) {
            log.error("SQLSession.getSessionWriteSet failed", e);
            throw new GenException("SQLSession.getSessionWriteSet", e);
        }
    }

    public synchronized Connection beginReadTxn() {
        if (!getIsInitialized()) {
            init();
        }

        Connection c = null;
        try {
            checkIfInSession();
            log.trace("beginReadTxn");
            var tCurr = Thread.currentThread();
            c = connectionPool.getConnection();
            sessionMap.put(tCurr, new TxnInfo(c));
        } catch (Exception e) {
            log.error("SQLSession.beginReadTxn failed", e);
            throw new GenException("SQLSession.beginReadTxn", e);
        }
        return c;
    }

    public boolean isRead() {
        var tCurr = Thread.currentThread();
        var ti = sessionMap.get(tCurr);
        return ti == null || ti.isRead;
    }

    public synchronized Connection beginWriteTxn() {
        if (!getIsInitialized()) {
            init();
        }

        Connection c = null;
        try {
            log.trace("beginWriteTxn");
            var tCurr = Thread.currentThread();
            c = connectionPool.getConnection();
            c.setAutoCommit(false);
            var ti = new TxnInfo(c);
            ti.isRead = false;
            sessionMap.put(tCurr, ti);
            getSessionWriteSet().clear();
        } catch (Exception e) {
            log.error("SQLSession.beginWriteTxn failed", e);
            throw new GenException("SQLSession.beginWriteTxn", e);
        }
        return c;
    }

    protected synchronized Connection getSession(boolean isRead) {
        Connection c = null;
        try {
            log.trace("getSession");
            if (getAutoCommit()) {
                c = isRead ? beginReadTxn() : beginWriteTxn();
            } else {
                var tCurr = Thread.currentThread();
                var ti = sessionMap.get(tCurr);
                if (ti == null) {
                    log.trace("getSession: no current Session");
                } else {
                    c = ti.con;
                }
            }
        } catch (Exception e) {
            log.error("SQLSession.getSession failed", e);
            throw new GenException("SQLSession.getSession", e);
        }
        return c;
    }

    public synchronized void commit() {
        Connection c = null;
        TxnInfo ti = null;
        try {
            var tCurr = Thread.currentThread();
            ti = sessionMap.get(tCurr);
            sessionMap.remove(tCurr);
            if (ti != null) {
                c = ti.con;
            }
            if (c == null) {
                log.warn("SQLSession.commit: releasing null Session");
                return;
            }
            if (!ti.isRead) {
                for (var retryCount = 0; retryCount < 3; retryCount++) {
                    var success = false;
                    try {
                        c.commit();
                        success = true;
                    } catch (Exception e) {
                        log.error("SQLSession.commit retry {}", retryCount, e);
                        if (retryCount == 2) {
                            throw e;
                        }
                    }
                    if (success) {
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.error("SQLSession.commit failed", e);
            throw new GenException("SQLSession.commit", e);
        } finally {
            try {
                if (ti != null && !ti.isRead && c != null) {
                    c.setAutoCommit(true);
                }
                if (c != null) {
                    connectionPool.releaseConnection(c);
                }
            } catch (Exception e) {
                log.error("SQLSession.commit cleanup failed", e);
            }
        }
    }

    public synchronized void commit(boolean abort) {
        TxnInfo ti = null;
        Connection c = null;
        try {
            var tCurr = Thread.currentThread();
            ti = sessionMap.get(tCurr);
            sessionMap.remove(tCurr);
            if (ti != null) {
                c = ti.con;
            }
            if (c == null) {
                log.warn("SQLSession.commit: releasing null Session");
                return;
            }
            if (!ti.isRead) {
                if (abort) {
                    c.rollback();
                } else {
                    c.commit();
                }
            }
        } catch (Exception e) {
            log.error("SQLSession.commit failed", e);
            throw new GenException("SQLSession.commit", e);
        } finally {
            try {
                if (ti != null && !ti.isRead && c != null) {
                    c.setAutoCommit(true);
                }
                if (c != null) {
                    connectionPool.releaseConnection(c);
                }
            } catch (Exception e) {
                log.error("SQLSession.commit cleanup failed", e);
            }
        }
    }
}
