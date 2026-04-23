/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.sql.Connection;
import java.util.HashMap;

import com.objectspace.beans.SerializableBean;

@SuppressWarnings("serial")
public class TxInfo extends SerializableBean {

    transient Connection con;
    boolean isRead = true;
    transient HashMap<String, HashMap<Integer, SerializableBean>> readSet = new HashMap<>();
    HashMap<String, HashMap<Integer, SerializableBean>> writeSet = new HashMap<>();

    TxInfo(Connection c) {
        con = c;
    }

    public Connection getCon() {
        return con;
    }

    public void setCon(Connection con) {
        this.con = con;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }

    public HashMap<String, HashMap<Integer, SerializableBean>> getReadSet() {
        return readSet;
    }

    public void setReadSet(HashMap<String, HashMap<Integer, SerializableBean>> readSet) {
        this.readSet = readSet;
    }

    public HashMap<String, HashMap<Integer, SerializableBean>> getWriteSet() {
        return writeSet;
    }

    public void setWriteSet(HashMap<String, HashMap<Integer, SerializableBean>> writeSet) {
        this.writeSet = writeSet;
    }
}
