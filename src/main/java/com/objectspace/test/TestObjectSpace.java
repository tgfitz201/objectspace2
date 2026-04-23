package com.objectspace.test;

import java.util.Collection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.ObjectSpaceMap;
import com.objectspace.sqlengine.SQLEngine;

public class TestObjectSpace {

  private static final Logger log = LoggerFactory.getLogger(TestObjectSpace.class);

  public static void main(String[] args) {
    var sql = SQLEngine.get("TTOOLS");
    var txm = sql.getTransactionMgr();
    var osm = new ObjectSpaceMap();
    osm.init("TTOOLS");

    try {
      txm.beginReadTxn();
      Collection<?> c = osm.getSpace("RestrictedParty").query("");
      c = osm.getSpace("RestrictedParty").query("");
      c = osm.getSpace("RestrictedParty").query("");
      log.info("Retrieved: {}", c.size());
      txm.commit();
    } catch (Exception e) {
      txm.rollback();
      throw new RuntimeException("TestObjectSpace", e);
    }
  }
}
