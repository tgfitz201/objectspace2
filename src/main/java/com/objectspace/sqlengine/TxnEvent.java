/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlengine;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import com.objectspace.beans.SerializableBean;

/**
 * TxnEvent - This event is fired whenever a Create, Update, or Remove Transaction
 * Occurs, and can contain the modified WriteSet (references to modified object) of
 * that transaction.
 *
 * @author Tim Fitzgerald
 * @version 3.1
 */
public class TxnEvent extends SerializableBean {

    public enum ActionType {CommitRead, CommitWrite, Abort}

    protected String engineName;
    protected ActionType action;
    private Set<Object> writeSet = new HashSet<>();

    public TxnEvent() {
    }

    public TxnEvent(String eName, ActionType anAction, Collection<?> aWriteSet) {
        engineName = eName;
        action = anAction;
        writeSet.addAll(aWriteSet);
    }

    public ActionType getAction() {
        return action;
    }

    public void setAction(ActionType action) {
        this.action = action;
    }

    public String getEngineName() {
        return engineName;
    }

    public void setEngineName(String engineName) {
        this.engineName = engineName;
    }

    public Set<Object> getWriteSet() {
        return writeSet;
    }

    public void setWriteSet(HashSet<Object> writeSet) {
        this.writeSet = writeSet;
    }
}
