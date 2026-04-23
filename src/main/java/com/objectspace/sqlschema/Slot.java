/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Slot - Represents one field mapping in a Class.
 *
 * @author Tim Fitzgerald
 */
class Slot implements Serializable {

    private static final Logger log = LoggerFactory.getLogger(Slot.class);

    String name;
    Class<?> type;
    String columnName;
    String ddlType;
    String ddlDef;
    transient Field slotField;

    public Slot(Field aField) {
        slotField = aField;
        setName(aField.getName());
        setColumnName(getName());
        setType(aField.getType());
        setDDLType(getDDLTypeFromType());
        setDDLDef(getColumnName() + "\t" + getDDLType());
    }

    public Slot(Field aField, String columnName) {
        slotField = aField;
        setName(aField.getName());
        setColumnName(columnName);
        setType(aField.getType());
        setDDLType(getDDLTypeFromType());
        setDDLDef(getColumnName() + "\t" + getDDLType());
    }

    public void init() {
    }

    public String getName() {
        return name;
    }

    public String getColumnName() {
        return columnName;
    }

    public Class<?> getType() {
        return type;
    }

    public String getDDLType() {
        return ddlType;
    }

    public String getDDLDef() {
        return ddlDef;
    }

    public Field getField() {
        return slotField;
    }

    public void setName(String aVal) {
        name = aVal;
    }

    public void setColumnName(String aVal) {
        columnName = aVal;
    }

    public void setType(Class<?> aVal) {
        type = aVal;
    }

    public void setDDLType(String aVal) {
        ddlType = aVal;
    }

    public void setDDLDef(String aVal) {
        ddlDef = aVal;
    }

    public String getHibernateMapping() {
        return "<property name=\"" + getName() + "\" column=\""
                + getColumnName() + "\"/>";
    }

    public void setInObject(Object anObj, ResultSet res) throws SQLException,
            IllegalAccessException {
        var key = getColumnName();
        if (getType() == int.class) {
            getField().setInt(anObj, res.getInt(key));
        } else if (getType() == Timestamp.class) {
            getField().set(anObj, res.getTimestamp(key));
        } else if (getType() == long.class) {
            getField().setLong(anObj, res.getLong(key));
        } else if (getType() == double.class) {
            getField().setDouble(anObj, res.getDouble(key));
        } else if (getType() == float.class) {
            getField().setFloat(anObj, res.getFloat(key));
        } else if (getType() == boolean.class) {
            getField().setBoolean(anObj, Boolean.parseBoolean(res.getString(key)));
        } else {
            var theField = res.getObject(key);
            if (theField == null && getType() == String.class) {
                theField = "";
            }
            getField().set(anObj, theField);
        }
    }

    public Object getArgFromObject(Object anObj) throws IllegalAccessException {
        if (getType() == boolean.class) {
            return String.valueOf(getField().getBoolean(anObj));
        } else {
            Object theObj = null;
            try {
                theObj = getField().get(anObj);
            } catch (Exception e) {
                log.error("Error getting field value: slot={}, column={}, ddlType={}, class={}, fieldType={}",
                        getName(), getColumnName(), getDDLType(),
                        anObj.getClass().getName(), getField().getType(), e);
            }
            if (theObj == null) {
                theObj = "";
            }
            return theObj;
        }
    }

    public String getDDLTypeFromType() {
        var ddlName = "VARCHAR(2048) NULL";
        if (getName().equals("key")) {
            ddlName = "VARCHAR(2048) NOT NULL";
        } else if (getName().equals("oid")) {
            ddlName = "BIGINT NOT NULL";
        } else if (getName().equals("lastMod")) {
            ddlName = "TIMESTAMP NOT NULL";
        } else if (getType() == String.class) {
            if (getName().contains("XML")) {
                ddlName = "XML NULL";
            }
        } else if (getType() == java.util.Date.class || getType() == java.sql.Date.class) {
            ddlName = "DATE NULL";
        } else if (getType() == boolean.class) {
            ddlName = "VARCHAR(8) NOT NULL";
        } else if (getType() == Integer.class || getType() == Long.class
                || getType() == int.class || getType() == long.class) {
            ddlName = "BIGINT NULL";
        } else if (getType() == float.class || getType() == double.class
                || getType() == Float.class || getType() == Double.class) {
            ddlName = "NUMERIC(14,3) NULL";
        }
        return ddlName;
    }
}
