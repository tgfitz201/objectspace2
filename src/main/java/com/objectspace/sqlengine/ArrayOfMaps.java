/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlengine;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ArrayOfMaps
 * <p/>
 * Returns 2 Dimensional keyed data as an ArrayOfMaps
 *
 * @author Tim Fitzgerald
 */
public class ArrayOfMaps extends ArrayList<HashMap<String, Object>> {

    private final ArrayList<String> names = new ArrayList<>();

    public ArrayOfMaps() {
    }

    public ArrayOfMaps(ResultSet rs) throws SQLException {
        names.addAll(getMapKeys(rs));
        super.clear();
        while (rs.next()) {
            var aMap = new HashMap<String, Object>();
            for (var aName : names) {
                aMap.put(aName, rs.getObject(aName));
            }
            add(aMap);
        }
    }

    public Object get(int i, String key) {
        var aMap = get(i);
        if (aMap == null) {
            return null;
        }
        return aMap.get(key);
    }

    public Object put(int i, String key, String val) {
        var aMap = get(i);
        if (aMap == null) {
            return null;
        }
        return aMap.put(key, val);
    }

    public List<Object> getValuesByKey(String key) {
        var results = new ArrayList<Object>();
        for (var aMap : this) {
            results.add(aMap.get(key));
        }
        return results;
    }

    protected ArrayList<String> getMapKeys(ResultSet rset) throws SQLException {
        var aMeta = rset.getMetaData();
        var fieldNames = new ArrayList<String>();
        var colNum = aMeta.getColumnCount();
        for (var i = 0; i < colNum; i++) {
            var fieldName = aMeta.getColumnName(i + 1);
            fieldNames.add(fieldName);
        }
        return fieldNames;
    }

    public List<Object> getMatchingFields(Object keyToMatch, Object valToMatch, Object targetKey) {
        var results = new ArrayList<Object>();
        for (var aMap : this) {
            if (valToMatch.equals(aMap.get(keyToMatch))) {
                results.add(aMap.get(targetKey));
            }
        }
        return results;
    }

    public List<String> getKeys() {
        return names;
    }
}
