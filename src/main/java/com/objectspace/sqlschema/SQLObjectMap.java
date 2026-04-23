/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlschema;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.sqlengine.ArrayOfMaps;
import com.objectspace.util.DateUtil;

/**
 * SQLObjectMap - Maps result sets to Object, ArrayOfMaps, and MapOfArrays.
 *
 * @author Tim Fitzgerald
 */
public class SQLObjectMap {

    private static final Logger log = LoggerFactory.getLogger(SQLObjectMap.class);

    protected ResultSetMetaData rsMeta;
    protected Class<?> mapClass;
    protected int mapNumber;
    protected ArrayList<String> mapNames = new ArrayList<>();
    protected HashMap<String, Field> mapFields = new HashMap<>();

    public SQLObjectMap() {
    }

    public SQLObjectMap(ResultSet rset, Class<?> aClass) throws SQLException {
        init(rset, aClass);
    }

    protected void init(ResultSet rset, Class<?> aClass) throws SQLException {
        this.rsMeta = rset.getMetaData();
        this.mapClass = aClass;

        var colNum = rsMeta.getColumnCount();
        mapNumber = 0;
        for (var i = 0; i < colNum; i++) {
            var rsFieldName = rsMeta.getColumnName(i + 1);
            var resultType = rsMeta.getColumnTypeName(i + 1);
            log.trace("ResultType: {}", resultType);

            Field aField = null;
            try {
                aField = aClass.getDeclaredField(rsFieldName);
                aField.setAccessible(true);
            } catch (Exception e) {
                // Field not found in class - skip
            }
            if (aField != null) {
                mapNumber++;
                mapNames.add(rsFieldName);
                mapFields.put(rsFieldName, aField);
            } else {
                log.warn("NotMapped: {}", rsFieldName);
            }
        }
    }

    public Collection<Object> mapCollection(ResultSet rset) {
        var aCol = new ArrayList<>();
        try {
            while (rset.next()) {
                var anObj = mapObject(rset);
                log.trace("AnObj: {}", anObj);
                aCol.add(anObj);
            }
        } catch (Exception e) {
            log.error("Error Mapping ResultSet", e);
        }
        return aCol;
    }

    public Collection<Object> mapCollection(ResultSet rset, int batchSize) {
        var aCol = new ArrayList<>();
        try {
            for (var i = 0; i < batchSize; i++) {
                if (!rset.next()) {
                    break;
                }
                var anObj = mapObject(rset);
                log.trace("AnObj: {}", anObj);
                aCol.add(anObj);
            }
        } catch (Exception e) {
            log.error("Error Mapping ResultSet", e);
        }
        return aCol;
    }

    public static ArrayOfMaps buildArrayOfMaps(ResultSet rset) {
        var aCol = new ArrayOfMaps();
        try {
            var keys = getMapKeys(rset);
            while (rset.next()) {
                var aMap = mapHashMap(rset, keys);
                log.trace("Map: {}", aMap);
                aCol.add(aMap);
            }
        } catch (Exception e) {
            log.error("SQLObjectMap.buildArrayOfMaps failed", e);
        }
        return aCol;
    }

    public static ArrayOfMaps buildArrayOfMaps(ResultSet rset, int batchSize) {
        var aCol = new ArrayOfMaps();
        try {
            var keys = getMapKeys(rset);
            for (var i = 0; i < batchSize; i++) {
                if (!rset.next()) {
                    break;
                }
                var aMap = mapHashMap(rset, keys);
                log.trace("Map: {}", aMap);
                aCol.add(aMap);
            }
        } catch (Exception e) {
            log.error("SQLObjectMap.buildArrayOfMaps failed", e);
        }
        return aCol;
    }

    public Object mapObject(ResultSet rset) {
        Object anObj = null;
        Object resVal = null;
        Field aField = null;

        for (var key : mapNames) {
            try {
                if (anObj == null) {
                    anObj = mapClass.getDeclaredConstructor().newInstance();
                }
                resVal = rset.getObject(key);
                if (resVal != null) {
                    aField = mapFields.get(key);
                    var fieldClass = aField.getType();
                    if (fieldClass == String.class) {
                        aField.set(anObj, resVal.toString());
                    } else if (fieldClass == float.class && resVal instanceof Double d) {
                        aField.setFloat(anObj, d.floatValue());
                    } else if (fieldClass == long.class && resVal instanceof Timestamp ts) {
                        aField.setLong(anObj, ts.getTime());
                    } else if (fieldClass == long.class && resVal instanceof Integer intVal) {
                        if ((key.contains("Date") || key.contains("date"))
                                && intVal != 0) {
                            var sDate = resVal.toString();
                            var yyyy = sDate.substring(0, 4);
                            var mm = sDate.substring(4, 6);
                            var dd = sDate.substring(6, 8);
                            var fmtDate = mm + "-" + dd + "-" + yyyy;
                            var parsedDate = new DateUtil().fromStringSql(fmtDate);
                            // long longDate = parsedDate.getTime();
                        }
                    } else {
                        aField.set(anObj, resVal);
                    }
                }
            } catch (Exception e) {
                log.warn("ErrorMapping: {} - {}", key, e.getMessage());
                if (resVal != null && aField != null) {
                    var resultType = resVal.getClass().getName();
                    var fieldType = aField.getType().getName();
                    log.warn("ErrorMapping: {}:{}:{} - {}", key, fieldType, resultType, e.getMessage());
                }
            }
        }
        return anObj;
    }

    public static ArrayList<String> getMapKeys(ResultSet rset) throws SQLException {
        var aMeta = rset.getMetaData();
        var fieldNames = new ArrayList<String>();
        var colNum = aMeta.getColumnCount();
        for (var i = 0; i < colNum; i++) {
            var fieldName = aMeta.getColumnName(i + 1);
            fieldNames.add(fieldName);
        }
        return fieldNames;
    }

    public static HashMap<String, Object> mapHashMap(ResultSet rset, ArrayList<String> mapKeys)
            throws SQLException {
        var aMap = new HashMap<String, Object>();
        for (var key : mapKeys) {
            try {
                var resVal = rset.getObject(key);
                if (resVal != null) {
                    aMap.put(key, resVal);
                }
            } catch (Exception e) {
                log.warn("ErrorMapping: {}", key);
            }
        }
        return aMap;
    }
}
