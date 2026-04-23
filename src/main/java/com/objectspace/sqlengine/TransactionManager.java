/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlengine;

import java.sql.Connection;
import java.sql.ResultSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.jms.JMSEventModel;
import com.objectspace.model.*;
import com.objectspace.service.Command;
import com.objectspace.syslog.SysLog;
import com.objectspace.util.StringUtils;

/**
 * TransactionManager
 * <p/>
 * Manage SQLEngine Transactions
 *
 * @author Tim Fitzgerald
 */
public class TransactionManager extends EventModel<TxnEvent> {

    private static final Logger log = LoggerFactory.getLogger(TransactionManager.class);

    protected SQLEngine se;

    TransactionManager(SQLEngine anEngine) {
        se = anEngine;
        var listenAndPublish = new JMSEventModel<TxnEvent>();
        listenAndPublish.setPublishJMSAsListener(true);
        this.addListener(listenAndPublish);
        listenAndPublish.init();
    }

    public Connection beginReadTxn() {
        return se.beginReadTxn();
    }

    public Connection beginWriteTxn() {
        se.getSessionWriteSet().clear();
        return se.beginWriteTxn();
    }

    public void commit() {
        if (!se.isRead()) {
            notify(TxnEvent.ActionType.CommitWrite);
        }
        se.commit();
    }

    public void rollback() {
        se.commit(true);
    }

    public void close(ResultSet rs) {
        se.close(rs);
    }

    /**
     * Execute a Command object locally in a read transaction.
     *
     * @param c the command to execute
     * @return the command after execution
     */
    public Object executeInReadTxn(Command c) {
        var rollback = true;
        TransactionManager txm = null;
        try {
            var app = StringUtils.getClassBasename(c);
            SysLog.start(app, "BatchUser", false, c.toXML());
            var sql = SQLEngine.get("TTOOLS");
            txm = sql.getTransactionMgr();
            txm.beginReadTxn();
            var result = c.execute();
            txm.commit();
            rollback = false;
            c.setResult(result);
            SysLog.finish("Completed", "");
        } catch (Throwable t) {
            c.setException(new RuntimeException("TransactionManager.executeInReadTxn:", t));
            log.error("executeInReadTxn failed", t);
            SysLog.error("CommandService.executeInReadTxn:" + t, t);
        } finally {
            if (rollback && txm != null) {
                txm.rollback();
            }
        }
        return c;
    }

    /**
     * Execute the command atomically in a write transaction.
     *
     * @param c the command to execute
     * @return the command after execution
     */
    public Object executeInWriteTxn(Command c) {
        var rollback = true;
        TransactionManager txm = null;
        try {
            var app = StringUtils.getClassBasename(c);
            SysLog.start(app, "BatchUser", false, c.toXML());
            var sql = SQLEngine.get("TTOOLS");
            txm = sql.getTransactionMgr();
            txm.beginWriteTxn();
            var result = c.execute();
            txm.commit();
            rollback = false;
            c.setResult(result);
            SysLog.finish("Completed", "");
        } catch (Throwable t) {
            c.setException(new RuntimeException("TransactionManager.executeInWriteTxn:", t));
            log.error("executeInWriteTxn failed", t);
            SysLog.error("TransactionManager.executeInWriteTxn:" + t, t);
        } finally {
            if (rollback && txm != null) {
                txm.rollback();
            }
        }
        return c;
    }

    /**
     * Notify Listeners of Update
     */
    public void notify(TxnEvent.ActionType a) {
        super.doEvent(
                new TxnEvent(se.getName(), TxnEvent.ActionType.CommitRead,
                        se.getSessionWriteSet()));
    }

    public void addCommand(String cmndName, String cmndSql) {
        se.addCommand(cmndName, cmndSql);
    }
}
