package com.objectspace.service.test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.service.Command;
import com.objectspace.sqlengine.ArrayOfMaps;
import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.sqlengine.TransactionManager;

/**
 * TestCommand1 - Run SQL getRestrictedParty query on the CommandService,
 * managing the transaction manually.
 *
 * <p>Prefer container-managed transactions where possible (see {@link TestCommand2}).</p>
 *
 * <ul>
 *   <li>Request: {@code String} - Number of RestrictedParties</li>
 *   <li>Response: {@code ArrayOfMaps} - Query results</li>
 * </ul>
 *
 * @author Tim Fitzgerald
 */
public class TestCommand1 extends Command<String, ArrayOfMaps> {

    private static final Logger log = LoggerFactory.getLogger(TestCommand1.class);

    @Override
    public ArrayOfMaps execute() {
        log.info("Running TestCommand1");
        SQLEngine sql;
        TransactionManager txm = null;
        ArrayOfMaps aom = null;

        try {
            sql = SQLEngine.get("TTOOLS");
            txm = sql.getTransactionMgr();
            String[] qArgs = {getRequest()};
            txm.beginReadTxn();
            aom = sql.read("getRestrictedParty", qArgs);
            txm.commit();
            log.debug("TestCommand1 result XML: {}", this.toXML());
        } catch (Exception e) {
            if (txm != null) {
                txm.rollback();
            }
            this.setException(e);
        }
        return aom;
    }

    public static void main(String[] args) {
        var c1 = new TestCommand1();
        c1.setRequest("20");
        try {
            ArrayOfMaps aom = c1.execute();
            if (aom != null) {
                c1.toXML();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
