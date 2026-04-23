/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.syslog;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.sql.Timestamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.beans.SerializableBean;
import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.sqlengine.TransactionManager;
import com.objectspace.sqlschema.ClassSchema;
import com.objectspace.util.DateUtil;
import com.objectspace.util.MailUtil;

/**
 * SysLogInfo - Mapped schema class for Email, Database and File logging
 *
 * @author Tim Fitzgerald
 */
public class SysLogInfo extends SerializableBean {

  private static final Logger log = LoggerFactory.getLogger(SysLogInfo.class);

  static public DateUtil dateFmt = new DateUtil("MM/dd/yyyy:hh:mm");
  static public ClassSchema cs = null;

  static public ClassSchema getClassSchema() {
    if (cs == null) {
      cs = new ClassSchema("SysLogInfo", "SYSLOG");
      cs.initSchema();
    }
    return cs;
  }

  String app;
  String messageType;
  Timestamp startTime;
  Timestamp currentTime;
  String uname;
  String statusType;
  String info = "";
  String runType;
  String requestOrResultXML = "";
  String stackTrace;

  SysLogInfo() {
  }

  SysLogInfo(String app, String uname) {
    this.app = app;
    this.uname = uname;
    var fd = dateFmt.toString();
    startTime = new Timestamp(dateFmt.fromString(fd).getTime());
    currentTime = startTime;
  }

  public String getApp() {
    return app;
  }

  public void setApp(String app) {
    this.app = app;
  }

  public Timestamp getCurrentTime() {
    return currentTime;
  }

  public void setCurrentTime(Timestamp currentTime) {
    this.currentTime = currentTime;
  }

  public String getInfo() {
    return info;
  }

  public void setInfo(String info) {
    this.info = info;
  }

  public String getMessageType() {
    return messageType;
  }

  public void setMessageType(String messageType) {
    this.messageType = messageType;
  }

  public String getRunType() {
    return runType;
  }

  public void setRunType(String runType) {
    this.runType = runType;
  }

  public String getStackTrace() {
    return stackTrace;
  }

  public void setStackTrace(String stackTrace) {
    this.stackTrace = stackTrace;
  }

  public Timestamp getStartTime() {
    return startTime;
  }

  public void setStartTime(Timestamp startTime) {
    this.startTime = startTime;
  }

  public String getStatusType() {
    return statusType;
  }

  public void setStatusType(String statusType) {
    this.statusType = statusType;
  }

  public String getUname() {
    return uname;
  }

  public void setUname(String uname) {
    this.uname = uname;
  }

  public String getRequestOrResult() {
    return requestOrResultXML;
  }

  public void setRequestOrResult(String requestOrResult) {
    this.requestOrResultXML = requestOrResult;
  }

  public String getInfo(String sep) {
    String sTime;
    String cTime;
    synchronized (dateFmt) {
      sTime = dateFmt.toString(startTime);
      cTime = dateFmt.toString(currentTime);
    }
    var sb = new StringBuilder();
    sb.append("<App>:").append(app).append(sep);
    sb.append("<Message>:").append(messageType).append(sep);
    sb.append("<Started>:").append(sTime).append(sep);
    sb.append("<Now>:").append(cTime).append(sep);
    sb.append("<User>:").append(uname).append(sep);
    sb.append("<Status>:").append(statusType).append(sep);
    sb.append("<Info>:").append(info).append(sep);
    if (stackTrace != null && !stackTrace.isEmpty()) {
      sb.append("<FailureReason>:").append(stackTrace).append("\n");
    }
    return sb.toString();
  }

  public synchronized void log() {
    boolean isWarn = MessageType.Warn.toString().equals(messageType);
    boolean isError = MessageType.Error.toString().equals(messageType);
    boolean isFinish = MessageType.Finish.toString().equals(messageType);
    boolean isStart = MessageType.Start.toString().equals(messageType);

    var output = getInfo(":");

    // Log All Output via SLF4J
    log.info(output);

    // Send Mail if Warning or Error
    if (SysLog.logToMail && (isWarn || isError)) {
      if (isWarn) {
        logToMail("SYSLOG<TradeToolsWarning>");
      } else {
        logToMail("SYSLOG<TradeToolsError>");
      }
    }

    // Log Start, Finish, Warn and Error methods to the database
    if (SysLog.logToDatabase
        && (isWarn || isError || isStart || isFinish || stackTrace != null)) {
      if (info.length() > 2000) {
        info = info.substring(0, 2000) + "<TRUNCATED>";
      }
      logToDatabase();
    }
  }

  public void logToDatabase() {
    SQLEngine sql;
    TransactionManager txm = null;

    try {
      sql = SQLEngine.get("SYSLOG");
      txm = sql.getTransactionMgr();

      txm.beginWriteTxn();
      getClassSchema().writeObject(this);
      txm.commit();
    } catch (Throwable t) {
      // Database logging is broken, log errors via SLF4J
      log.error("SysLog<logToDatabase>Error: {}", t.getMessage(), t);
      try {
        if (txm != null) {
          txm.rollback();
        }
      } catch (Throwable t1) {
        log.error("SysLog<logToDatabase>ErrorInRollback: {}", t1.getMessage(), t1);
      }
    }
  }

  public void logToMail(String title) {
    try {
      MailUtil.get("SYSLOG").sendMail(title, getInfo("\n"));
    } catch (Throwable t) {
      // Mail logging is broken, log errors via SLF4J
      log.error("SysLog<logToMail>Error: {}", t.getMessage(), t);
    }
  }

  /**
   * Sets stackTrace from throwable as String
   */
  public void setStackTraceAsString(Throwable t) {
    if (t == null) {
      setStackTrace("");
      return;
    }
    try (var bytes = new ByteArrayOutputStream();
         var writer = new PrintWriter(bytes, true)) {
      t.printStackTrace(writer);
      this.setStackTrace(bytes.toString());
    } catch (Exception e) {
      log.error("Failed to convert stack trace to string", e);
    }
  }
}
