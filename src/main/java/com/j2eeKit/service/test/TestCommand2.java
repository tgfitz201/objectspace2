package com.j2eeKit.service.test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.j2eeKit.service.Command;
import com.j2eeKit.sqlengine.MapOfArrays;
import com.j2eeKit.sqlengine.SQLEngine;
import com.j2eeKit.sqlengine.TransactionManager;

/**
 * TestCommand2 - Run SQL getRestrictedParty query in a read-only transaction,
 * allowing the CommandService to manage the transaction.
 *
 * <ul>
 *   <li>Request: {@code String} - Number of RestrictedParties</li>
 *   <li>Response: {@code MapOfArrays} - Query results</li>
 * </ul>
 *
 * @author Tim Fitzgerald
 */
public class TestCommand2 extends Command<String, MapOfArrays> {

    private static final Logger log = LoggerFactory.getLogger(TestCommand2.class);

    @Override
    public MapOfArrays execute() {
        Object[] args = {getRequest()};
        MapOfArrays result = SQLEngine.get("TTOOLS").readMOA("getRestrictedParty", args);
        log.debug("TestCommand2 result XML: {}", this.toXML());
        return result;
    }

    public static void main(String[] args) {
        var c2 = new TestCommand2();
        c2.setRequest("20");
        try {
            SQLEngine sql = SQLEngine.get("TTOOLS");
            TransactionManager txm = sql.getTransactionMgr();
            c2 = (TestCommand2) txm.executeInReadTxn(c2);
            MapOfArrays aom = c2.getResult();
            if (aom != null) {
                c2.toXML();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
