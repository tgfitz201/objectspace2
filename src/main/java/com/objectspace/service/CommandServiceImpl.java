/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.sqlengine.TransactionManager;
import com.objectspace.syslog.SysLog;
import com.objectspace.util.StringUtils;

/**
 * Spring-managed implementation of the {@link CommandService}.
 *
 * <ul>
 *   <li>ping - Service health check</li>
 *   <li>execute - Run a command outside any managed transaction</li>
 *   <li>executeInReadTxn - Run a command in a read-only transaction</li>
 *   <li>executeInWriteTxn - Run a command in a write transaction</li>
 * </ul>
 *
 * @author Tim Fitzgerald
 */
@Service
public class CommandServiceImpl implements CommandService {

    private static final Logger log = LoggerFactory.getLogger(CommandServiceImpl.class);

    @Override
    public boolean ping() {
        log.info("CommandService.ping");
        return true;
    }

    @Override
    public Command<?, ?> execute(Command<?, ?> c) {
        try {
            String app = StringUtils.getClassBasename(c);
            SysLog.start(app, "system", false, c.toXML());
            setResultUnchecked(c, c.execute());
            SysLog.finish("Completed", "");
        } catch (Exception e) {
            c.setException(new RuntimeException("CommandService.execute:", e));
            log.error("CommandService.execute: {}", e.getMessage(), e);
            SysLog.error("CommandService.execute:" + e, e);
        }
        return c;
    }

    @Override
    public Command<?, ?> executeInReadTxn(Command<?, ?> c) {
        boolean rollback = true;
        TransactionManager txm = null;
        try {
            String app = StringUtils.getClassBasename(c);
            SysLog.start(app, "system", false, c.toXML());
            SQLEngine sql = SQLEngine.get("TTOOLS");
            txm = sql.getTransactionMgr();
            txm.beginReadTxn();
            setResultUnchecked(c, c.execute());
            txm.commit();
            rollback = false;
            SysLog.finish("Completed", "");
        } catch (Exception e) {
            c.setException(new RuntimeException("CommandService.executeInReadTxn:", e));
            log.error("CommandService.executeInReadTxn: {}", e.getMessage(), e);
            SysLog.error("CommandService.executeInReadTxn:" + e, e);
        } finally {
            if (rollback && txm != null) {
                txm.rollback();
            }
        }
        return c;
    }

    @Override
    public Command<?, ?> executeInWriteTxn(Command<?, ?> c) {
        boolean rollback = true;
        TransactionManager txm = null;
        try {
            String app = StringUtils.getClassBasename(c);
            SysLog.start(app, "system", false, c.toXML());
            SQLEngine sql = SQLEngine.get("TTOOLS");
            txm = sql.getTransactionMgr();
            txm.beginWriteTxn();
            setResultUnchecked(c, c.execute());
            txm.commit();
            rollback = false;
            SysLog.finish("Completed", "");
        } catch (Exception e) {
            c.setException(new RuntimeException("CommandService.executeInWriteTxn:", e));
            log.error("CommandService.executeInWriteTxn: {}", e.getMessage(), e);
            SysLog.error("CommandService.executeInWriteTxn:" + e, e);
        } finally {
            if (rollback && txm != null) {
                txm.rollback();
            }
        }
        return c;
    }

    @SuppressWarnings("unchecked")
    private <R> void setResultUnchecked(Command<?, R> c, Object result) {
        c.setResult((R) result);
    }
}
