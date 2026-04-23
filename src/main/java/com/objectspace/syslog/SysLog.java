/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.syslog;

import java.sql.Timestamp;
import java.util.Date;
import java.util.HashMap;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.util.PropUtils;

/**
 * SysLog - Class for Email, Database and File logging
 *
 * @author Tim Fitzgerald
 */
enum MessageType {
  Info, Trace, Warn, Error, Start, Finish, Process
}

enum RunType {
  Batch, Service
}

enum StatusType {
  Starting, Finishing, InProcess, InWaiting, InError
}

public class SysLog {

  private static final Logger log = LoggerFactory.getLogger(SysLog.class);

  static boolean warn = true;
  static boolean trace = false;
  static boolean logToMail = false;
  static boolean logToDatabase = true;

  /**
   * Thread->SysLogInfo Mapping
   */
  static public HashMap<Thread, SysLogInfo> sysLogInfoMap = new HashMap<>();

  static public synchronized SysLogInfo getInfo() {
    var t = Thread.currentThread();
    var sli = sysLogInfoMap.get(t);
    if (sli == null) {
      sli = new SysLogInfo();
      sysLogInfoMap.put(t, sli);
    }
    return sli;
  }

  static public synchronized SysLogInfo removeInfo() {
    var t = Thread.currentThread();
    return sysLogInfoMap.remove(t);
  }

  static public void start(String app, String uname, boolean isBatch,
      String reqOrResult) {
    removeInfo();
    var sli = getInfo();
    sli.setMessageType(MessageType.Start.toString());
    sli.setApp(app);
    sli.setUname(uname);
    var now = new Timestamp(new Date().getTime());
    sli.setStartTime(now);
    sli.setCurrentTime(now);
    sli.setStatusType(StatusType.Starting.toString());
    sli.setRunType(isBatch ? RunType.Batch.toString() : RunType.Service.toString());
    sli.setRequestOrResult(reqOrResult);
    sli.setKey(sli.getCurrentTime().getTime() + "");
    sli.log();
  }

  static public void finish(String info, String reqOrResult) {
    var now = new Timestamp(new Date().getTime());
    var sli = getInfo();
    sli.setMessageType(MessageType.Finish.toString());
    sli.setCurrentTime(now);
    sli.setStatusType(StatusType.Finishing.toString());
    sli.setInfo(info);
    sli.setRequestOrResult(reqOrResult);
    sli.setKey(sli.getCurrentTime().toString());
    sli.log();
  }

  static public void info(String info, Throwable t) {
    var now = new Timestamp(new Date().getTime());
    var sli = getInfo();
    sli.setMessageType(MessageType.Info.toString());
    sli.setCurrentTime(now);
    sli.setStatusType(StatusType.InProcess.toString());
    sli.setInfo(info);
    sli.setStackTraceAsString(t);
    sli.setKey(sli.getCurrentTime().toString());
    sli.log();
  }

  static public void trace(String info, Throwable t) {
    if (!trace) return;
    var now = new Timestamp(new Date().getTime());
    var sli = getInfo();
    sli.setMessageType(MessageType.Trace.toString());
    sli.setCurrentTime(now);
    sli.setStatusType(StatusType.InProcess.toString());
    sli.setInfo(info);
    sli.setStackTraceAsString(t);
    sli.setKey(sli.getCurrentTime().toString());
    sli.log();
  }

  static public void warn(String info, Throwable t) {
    if (!warn) return;
    var now = new Timestamp(new Date().getTime());
    var sli = getInfo();
    sli.setMessageType(MessageType.Warn.toString());
    sli.setCurrentTime(now);
    sli.setStatusType(StatusType.InProcess.toString());
    sli.setInfo(info);
    sli.setStackTraceAsString(t);
    sli.setKey(sli.getCurrentTime().toString());
    sli.log();
  }

  static public void error(String info, Throwable t) {
    var now = new Timestamp(new Date().getTime());
    var sli = getInfo();
    sli.setMessageType(MessageType.Error.toString());
    sli.setCurrentTime(now);
    sli.setStatusType(StatusType.InError.toString());
    sli.setInfo(info);
    sli.setStackTraceAsString(t);
    sli.setKey(sli.getCurrentTime().toString());
    sli.log();
  }

  static {
    // Static Initializer to set defaults
    Properties props = PropUtils.getFromKey("SYSLOG");
    warn = PropUtils.getboolean("warn", true, props);
    trace = PropUtils.getBoolean("trace", false, props);
    var sname = PropUtils.getString("output", "System.out", props);

    try {
      if (!"System.out".equals(sname) && !"System.err".equals(sname)) {
        log.info("SysLog output configured to: {}", sname);
      }
    } catch (Exception e) {
      log.error("SysLog.staticInit: {}", e.getMessage(), e);
    }
  }
}
