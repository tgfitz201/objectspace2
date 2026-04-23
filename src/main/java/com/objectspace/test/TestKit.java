package com.objectspace.test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.sqlengine.SQLEngine;

public class TestKit {

  private static final Logger log = LoggerFactory.getLogger(TestKit.class);

  public static void main(String[] args) {
    var sql = SQLEngine.get("TTOOLS");
    var txm = sql.getTransactionMgr();
    String[] qArgs = {"10"};
    var rh = new ResultHolder();

    try {
      txm.beginReadTxn();
      var aom = sql.read("getDeniedParty", qArgs);
      var moa = sql.readMOA("getDeniedParty", qArgs);
      txm.commit();

      // Set Results and Print
      rh.setAom(aom);
      rh.setMoa(moa);
      rh.setKey("getDeniedParty");
      log.info("{}", rh.toXML());
    } catch (Exception e) {
      txm.rollback();
      throw new RuntimeException("TestKit", e);
    }
  }
}
