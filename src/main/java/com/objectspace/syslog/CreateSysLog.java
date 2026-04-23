/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.syslog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.service.Command;
import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.sqlengine.TransactionManager;
import com.objectspace.sqlschema.ClassSchema;

class SchemaRequest {
  String schemaName = "SysLogInfo";
  String engineName = "SYSLOG";
}

public class CreateSysLog extends Command<SchemaRequest, ClassSchema> {

  private static final Logger log = LoggerFactory.getLogger(CreateSysLog.class);

  /**
   * CreateSysLog - Command to Execute Schema load of Class-Database Mapping
   * for SysLogInfo class
   *
   * Request - String (Schema name) Response - ClassSchema (the schema object)
   *
   * Must be called in a writeTransaction CommandService->callInWriteTxn()
   *
   * @author Tim Fitzgerald
   */
  @Override
  public ClassSchema execute() {
    var sr = getRequest();
    var cs = new ClassSchema(sr.schemaName, sr.engineName);
    cs.dropSchema();
    cs.createSchema();
    setResult(cs);
    return getResult();
  }

  public static void main(String[] args) {
    var sr = new SchemaRequest();
    var rs = new CreateSysLog();
    rs.setRequest(sr);
    TransactionManager txm = null;
    boolean committed = false;

    try {
      var s = SQLEngine.get(sr.engineName);
      txm = s.getTransactionMgr();
      txm.beginWriteTxn();
      rs.execute();
      var cs = rs.getResult();
      txm.commit();
      committed = true;
      log.info("{}", cs.toXML());
    } catch (Exception e) {
      log.error("CreateSysLog: {}", e.toString(), e);
    } finally {
      if (!committed && txm != null) {
        txm.rollback();
      }
    }
  }
}
