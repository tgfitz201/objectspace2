/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.sql.Blob;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.beans.SerializableBean;
import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.util.GenException;
import com.objectspace.util.PropUtils;

/**
 * ClassSchema - Auto Manage JavaBean to Database Schema mapping.
 *
 * @author Tim Fitzgerald
 */
public class ClassSchema extends Schema {

    private static final Logger log = LoggerFactory.getLogger(ClassSchema.class);

    String engineName;

    public ClassSchema() {
    }

    public ClassSchema(String name, String engine) {
        setName(name);
        setEngineName(engine);

        var p = PropUtils.getFromKey(getEngineName());
        var className = PropUtils.getString(getName() + ".class", null, p);
        var tableName = PropUtils.getString(getName() + ".table", null, p);
        var primKeyName = PropUtils.getString(getName() + ".key", null, p);
        var indxs = PropUtils.getList(getName() + ".indexes", indexes, p);
        var iSlots = PropUtils.getList(getName() + ".ignoreSlots", ignoreSlots, p);
        isBlobEnabled = PropUtils.getboolean(getName() + ".blobEnabled", false, p);
        isClobEnabled = PropUtils.getboolean(getName() + ".clobEnabled", false, p);
        isXMLEnabled = PropUtils.getboolean(getName() + ".xmlEnabled", false, p);
        isUseText = PropUtils.getboolean(getName() + ".useText", false, p);
        if (isBlobEnabled) {
            isCompressed = PropUtils.getboolean(getName() + ".compressed", false, p);
        }
        init(className, tableName, primKeyName, indxs, iSlots);
    }

    public ClassSchema(String className, String tableName, String engineName) {
        super(className, tableName);
        this.engineName = engineName;
    }

    public ClassSchema(String className, String tableName, String primKeyName,
                        ArrayList<String> indexes, ArrayList<String> islots) {
        super(className, tableName, primKeyName, indexes, islots);
    }

    public String getEngineName() {
        return engineName;
    }

    public void setEngineName(String engineName) {
        this.engineName = engineName;
    }

    public SQLEngine getEngine() {
        return SQLEngine.get(engineName);
    }

    public void createSchema() {
        getEngine().writeSql(getTableSql());
        getEngine().writeSql(getCreateSeqSQL());
        for (var indxSql : getIndexSql()) {
            getEngine().writeSql(indxSql);
        }
    }

    public void dropSchema() {
        try {
            getEngine().writeSql(super.getDropSql());
        } catch (RuntimeException e) {
            log.warn("Could not drop schema table", e);
        }
        try {
            getEngine().writeSql(super.getDropSeqSql());
        } catch (RuntimeException e) {
            log.warn("Could not drop schema sequence: {}", e.toString());
        }
    }

    public void initSchema() {
        getEngine().addCommand(getReadSqlCmnd(), getReadSql());
        getEngine().addCommand(getWriteSqlCmnd(), getWriteSql());
        getEngine().addCommand(getDeleteSqlCmnd(), getDeleteSql());
        getEngine().addCommand(getNextValCmnd(), getNextValCmnd());
    }

    public ArrayList<Object> getArgsFromObj(Object anObj) {
        var args = new ArrayList<>();
        try {
            for (var aSlot : slots) {
                if (aSlot.getName().equals("oid")
                        && (((SerializableBean) anObj).getOid() == 0)) {
                    args.add(getNextOid());
                } else {
                    args.add(aSlot.getArgFromObject(anObj));
                }
            }
            if (isBlobEnabled()) {
                args.add(ObjectStream.getBinStreamFromObject(anObj, isCompressed()));
            } else if (isClobEnabled()) {
                args.add(((SerializableBean) anObj).toXML());
            } else if (isXMLEnabled()) {
                var xml = ((SerializableBean) anObj).toXML();
                if (isUseText()) {
                    args.add(xml);
                } else {
                    // XML native types require a database-specific plugin.
                    // Override getXmlObjectFromString(Connection, String) to provide support.
                    var xmlObj = getXmlObjectFromString(getEngine().getConnection(), xml);
                    args.add(xmlObj);
                }
            }
        } catch (Exception e) {
            log.error("ClassSchema.getArgsFromObj failed", e);
        }
        return args;
    }

    /**
     * Extension point for database-specific XML type creation.
     * Override this method to plug in vendor-specific XML handling (e.g. Oracle XMLType).
     */
    protected Object getXmlObjectFromString(java.sql.Connection connection, String xml) {
        // Default implementation returns the XML string itself.
        // For Oracle, override and use: XMLType.createXML(connection, xml)
        return xml;
    }

    /**
     * Extension point for reading XML from a ResultSet column.
     * Override this method to plug in vendor-specific XML reading.
     */
    protected String getXmlStringFromResultSet(ResultSet res, String columnName) throws SQLException {
        // Default implementation reads as a plain string
        return res.getString(columnName);
    }

    public Object getObjectFromResult(ResultSet res) throws SQLException {
        Object anObj = null;
        String key = null;
        try {
            if (isBlobEnabled()) {
                anObj = res.getObject("JBLOB");
                if (anObj == null) {
                    return null;
                }
                if (anObj instanceof Blob aBlob) {
                    anObj = ObjectStream.getObjectFromStream(aBlob.getBinaryStream(), isCompressed());
                }
                return anObj;
            } else if (isClobEnabled()) {
                var theXML = res.getString("JCLOB");
                return SerializableBean.fromXML(theXML);
            } else if (isXMLEnabled()) {
                var xmlString = getXmlStringFromResultSet(res, "JXML");
                return SerializableBean.fromXML(xmlString);
            }

            anObj = this.schemaClass.getDeclaredConstructor().newInstance();
            var meta = res.getMetaData();
            var cols = meta.getColumnCount();
            for (var i = 1; i <= cols; i++) {
                key = meta.getColumnLabel(i);
                if (key.equals("JBLOB")) {
                    continue;
                }
                var aSlot = slotByColMap.get(key);
                if (aSlot == null) {
                    continue;
                }
                aSlot.setInObject(anObj, res);
            }
        } catch (Exception e) {
            log.error("ClassSchema.getObjectFromResult: {}", key, e);
            throw new GenException("ClassSchema.getObjectFromResult", e);
        }
        return anObj;
    }

    public void deleteByQuery(String aQuery) {
        var sql = super.deleteByQuerySql(aQuery);
        getEngine().writeSql(sql);
    }

    public Object readObject(String aKey) {
        Object result = null;
        ResultSet rs = null;
        try {
            var args = new ArrayList<>();
            args.add(aKey);
            rs = getEngine().readCommandRS(getReadSqlCmnd(), args);
            if (rs == null) {
                return null;
            }
            if (!rs.next()) {
                return null;
            }
            result = this.getObjectFromResult(rs);
        } catch (Exception e) {
            throw new GenException("ClassSchema.readObject", e);
        } finally {
            getEngine().close(rs);
        }
        return result;
    }

    public ArrayList<Object> getKeys(String queryWhere) {
        var results = new ArrayList<>();
        ResultSet rs = null;
        try {
            var query = "select " + getPrimKeyName() + " from " + getTableName();
            if (queryWhere != null && !queryWhere.isEmpty()) {
                query = query + " where " + queryWhere;
            }
            rs = getEngine().readSql(query);
            if (rs == null) {
                return results;
            }
            while (rs.next()) {
                results.add(rs.getObject(this.getPrimKeyName()));
            }
        } catch (Exception e) {
            log.error("ClassSchema.getKeys failed", e);
            throw new GenException("ClassSchema.getKeys", e);
        } finally {
            if (rs != null) {
                close(rs);
            }
        }
        return results;
    }

    public int getNextOid() {
        ResultSet rs = null;
        try {
            var query = "select " + getTableName() + "SEQ" + ".nextval from DUAL";
            rs = getEngine().readSql(query);
            rs.next();
            return rs.getInt("NEXTVAL");
        } catch (Exception e) {
            log.error("ClassSchema.getNextKey failed", e);
            throw new GenException("ClassSchema.getNextKey", e);
        } finally {
            close(rs);
        }
    }

    public Object writeObject(Object obj) {
        var args = getArgsFromObj(obj);
        getEngine().write(getWriteSqlCmnd(), args);
        return obj;
    }

    public void deleteObject(String aKey) {
        var args = new ArrayList<>();
        args.add(aKey);
        getEngine().write(getDeleteSqlCmnd(), args);
    }

    public String getReadSqlCmnd() {
        return getTableName() + "Read";
    }

    public String getWriteSqlCmnd() {
        return getTableName() + "Write";
    }

    public String getDeleteSqlCmnd() {
        return getTableName() + "Delete";
    }

    public String getNextValCmnd() {
        return getTableName() + "SEQ.nextVal";
    }

    public void close(ResultSet rs) {
        getEngine().close(rs);
    }
}
