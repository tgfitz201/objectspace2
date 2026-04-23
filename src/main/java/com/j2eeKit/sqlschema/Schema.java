/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.sqlschema;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.j2eeKit.beans.SerializableBean;
import com.j2eeKit.util.ObjectUtils;
import com.j2eeKit.util.StringUtils;

/**
 * Schema - Represents a class to database DDL schema mapping.
 *
 * @author Tim Fitzgerald
 */
public class Schema extends SerializableBean {

    private static final Logger log = LoggerFactory.getLogger(Schema.class);

    String name = null;
    String primKeyName = null;
    String className = null;
    String tableName = null;
    Class<?> schemaClass = null;
    ArrayList<String> indexes = new ArrayList<>();
    ArrayList<String> ignoreSlots = new ArrayList<>();
    boolean isBlobEnabled = false;
    boolean isCompressed = false;
    boolean isXMLEnabled = false;
    boolean isClobEnabled = false;
    boolean isUseText = true;

    ArrayList<Slot> slots = new ArrayList<>();
    HashMap<String, Slot> slotMap = new HashMap<>();
    transient HashMap<String, Slot> slotByColMap = new HashMap<>();

    public Schema() {
    }

    public Schema(String className, String tableName) {
        init(className, tableName, primKeyName, indexes, ignoreSlots);
    }

    public Schema(String className, String tableName, String primKeyName,
                  ArrayList<String> indexes, ArrayList<String> islots) {
        init(className, tableName, primKeyName, indexes, islots);
    }

    public void init(String className, String tableName, String primKeyName,
                     ArrayList<String> indexes, ArrayList<String> islots) {
        setClassName(className);
        setTableName(tableName);
        setPrimKeyName(primKeyName);
        setIndexes(indexes);
        setIgnoreSlots(islots);
        init();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String val) {
        className = val;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String val) {
        tableName = val;
    }

    public void setSchemaClass(Class<?> schemaClass) {
        this.schemaClass = schemaClass;
    }

    public String getPrimKeyName() {
        return primKeyName;
    }

    public void setPrimKeyName(String val) {
        primKeyName = val;
    }

    public ArrayList<String> getIndexes() {
        return indexes;
    }

    public void setIndexes(ArrayList<String> val) {
        indexes = val;
    }

    public ArrayList<String> getIgnoreSlots() {
        return ignoreSlots;
    }

    public void setIgnoreSlots(ArrayList<String> val) {
        ignoreSlots = val;
    }

    public boolean isBlobEnabled() {
        return isBlobEnabled;
    }

    public void setBlobEnabled(boolean val) {
        isBlobEnabled = val;
    }

    public boolean isCompressed() {
        return isCompressed;
    }

    public void setCompressed(boolean isCompressed) {
        this.isCompressed = isCompressed;
    }

    public boolean isXMLEnabled() {
        return isXMLEnabled;
    }

    public void setXMLEnabled(boolean isXMLEnabled) {
        this.isXMLEnabled = isXMLEnabled;
    }

    public boolean isClobEnabled() {
        return isClobEnabled;
    }

    public void setClobEnabled(boolean isClobEnabled) {
        this.isClobEnabled = isClobEnabled;
    }

    public boolean isUseText() {
        return isUseText;
    }

    public void setUseText(boolean isUseText) {
        this.isUseText = isUseText;
    }

    public static String[] getKeyWords() {
        return keyWords;
    }

    public Class<?> getSchemaClass() {
        return schemaClass;
    }

    public ArrayList<Slot> getSlots() {
        return slots;
    }

    public void init() {
        try {
            schemaClass = Class.forName(getClassName());
            log.trace("isBlobEnabled: {}", this.isBlobEnabled());

            var classToMap = schemaClass;
            var classes = ObjectUtils.getClasses(classToMap);
            for (var currentType : classes) {
                var subFields = currentType.getDeclaredFields();
                for (var element : subFields) {
                    if (Modifier.isStatic(element.getModifiers())) {
                        continue;
                    }
                    if (!element.canAccess(null)) {
                        element.setAccessible(true);
                    }
                    if (element.getType().isPrimitive()
                            || element.getType() == String.class
                            || element.getType() == Long.class
                            || element.getType() == Integer.class
                            || element.getType() == Float.class
                            || element.getType() == Boolean.class
                            || element.getType() == java.util.Date.class
                            || element.getType() == java.sql.Date.class
                            || element.getType() == java.sql.Timestamp.class
                            || element.getType() == Enum.class
                            || "key".equals(element.getName())) {
                        var slotName = element.getName();
                        var columnName = StringUtils.toOracleColumn(slotName);
                        if (isKeyword(columnName)) {
                            columnName = columnName + "_";
                        }
                        if (this.isIgnoredSlot(slotName)) {
                            continue;
                        }
                        var aSlot = new Slot(element, columnName);
                        slots.add(aSlot);
                        slotMap.put(slotName, aSlot);
                        slotByColMap.put(columnName, aSlot);
                    }
                }
            }
        } catch (Exception e) {
            log.error("Schema.init failed", e);
        }
    }

    public String getTableSql() {
        var sbuf = new StringBuilder("create table " + getTableName() + " (\n\t");

        var colAdded = false;
        for (var aSlot : slots) {
            if (colAdded) {
                sbuf.append(",\n\t");
            } else {
                colAdded = true;
            }
            sbuf.append(aSlot.getDDLDef());
        }

        if (isBlobEnabled()) {
            sbuf.append(",\n\tJBLOB BLOB NULL");
        } else if (isClobEnabled()) {
            sbuf.append(",\n\tJCLOB CLOB NULL");
        } else if (isXMLEnabled()) {
            sbuf.append(",\n\tJXML XML NULL");
        }

        sbuf.append(getPrimaryConstraint());
        sbuf.append(")");
        return sbuf.toString();
    }

    public String getPrimaryConstraint() {
        var primKey = getPrimKeyName();
        if (primKey == null) {
            return "";
        }
        return ",\n\tCONSTRAINT XPK" + this.getTableName() + " PRIMARY KEY ("
                + primKey + ")";
    }

    public ArrayList<String> getIndexSql() {
        var indexSql = new ArrayList<String>();
        var indxId = 0;
        for (var idx : indexes) {
            var nextIndx = getIndexSql(idx, indxId++);
            indexSql.add(nextIndx);
        }
        return indexSql;
    }

    public String getIndexSql(String anIndex, int i) {
        var aSlot = slotMap.get(anIndex);
        var indxColName = aSlot.getColumnName();
        return "CREATE INDEX INDX" + getTableName() + i + " ON "
                + getTableName() + " (" + indxColName + ")";
    }

    public String getCreateSeqSQL() {
        return "create sequence " + getTableName() + "SEQ";
    }

    public String getDropSql() {
        return "drop table " + getTableName();
    }

    public String getDropSeqSql() {
        return "drop sequence " + getTableName() + "SEQ";
    }

    public String getReadSql() {
        return "select * from " + getTableName() + " where " + getPrimKeyName() + " = ?";
    }

    public String getWriteSql() {
        return "insert into " + getTableName() + " values (??)";
    }

    public String getDeleteSql() {
        return "delete from " + getTableName() + " where " + getPrimKeyName() + " = ?";
    }

    public String deleteByQuerySql(String aQuery) {
        return "delete from " + getTableName() + " where " + aQuery;
    }

    public boolean isKeyword(String word) {
        for (var element : keyWords) {
            if (word.equals(element)) {
                return true;
            }
        }
        return false;
    }

    public boolean isIgnoredSlot(String word) {
        for (var slotName : this.getIgnoreSlots()) {
            if (word.equals(slotName)) {
                return true;
            }
        }
        return false;
    }

    static String[] keyWords = {
        "ACCESS", "ELSE", "MODIFY", "START", "ADD",
        "EXCLUSIVE", "NOAUDIT", "SELECT", "ALL", "EXISTS", "NOCOMPRESS",
        "SESSION", "ALTER", "FILE", "NOT", "SET", "AND", "FLOAT", "NOTFOUND",
        "SHARE", "ANY", "FOR", "NOWAIT", "SIZE", "ARRAYLEN", "FROM", "NULL",
        "SMALLINT", "AS", "GRANT", "NUMBER", "SQLBUF", "ASC", "GROUP", "OF",
        "SUCCESSFUL", "AUDIT", "HAVING", "OFFLINE", "SYNONYM", "BETWEEN",
        "IDENTIFIED", "ON", "SYSDATE", "BY", "IMMEDIATE", "ONLINE", "TABLE",
        "CHAR", "IN", "OPTION", "THEN", "CHECK", "INCREMENT", "OR", "TO",
        "CLUSTER", "INDEX", "ORDER", "TRIGGER", "COLUMN", "INITIAL", "PCTFREE",
        "UID", "COMMENT", "INSERT", "PRIOR", "UNION", "COMPRESS", "INTEGER",
        "PRIVILEGES", "UNIQUE", "CONNECT", "INTERSECT", "PUBLIC", "UPDATE",
        "CREATE", "INTO", "RAW", "USER", "CURRENT", "IS", "RENAME", "VALIDATE",
        "DATE", "LEVEL", "RESOURCE", "VALUES", "DECIMAL", "LIKE", "REVOKE",
        "VARCHAR", "DEFAULT", "LOCK", "ROW", "VARCHAR2", "DELETE", "LONG",
        "ROWID", "VIEW", "DESC", "MAXEXTENTS", "ROWLABEL", "WHENEVER",
        "DISTINCT", "MINUS", "ROWNUM", "WHERE", "DROP", "MODE", "ROWS", "WITH"
    };

    public static void main(String[] args) {
        var s = new Schema("com.fedex.dpparser.DeniedParty", "DeniedParty");
        log.info("Table SQL:\n{}", s.getTableSql());
        log.info("Sequence SQL:\n{}", s.getCreateSeqSQL());
    }
}
