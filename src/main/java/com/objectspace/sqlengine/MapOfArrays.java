/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.sqlengine;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * MapOfArrays
 * <p/>
 * Returns 2 Dimensional keyed and indexed data as a Map of Arrays.
 * Saves manual manipulation of 2D keyed data.
 * More efficient than ArrayOfMaps in some cases.
 */
public class MapOfArrays extends HashMap<String, ArrayList<Object>> {

    private final ArrayList<String> names = new ArrayList<>();

    public MapOfArrays() {
    }

    public MapOfArrays(ResultSet rs) throws SQLException {
        super.clear();
        names.addAll(getMapKeys(rs));

        for (var aName : names) {
            put(aName, new ArrayList<>());
        }

        while (rs.next()) {
            for (var aName : names) {
                var a = get(aName);
                a.add(rs.getObject(aName));
            }
        }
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

    public List<String> getKeys() {
        return names;
    }

    public Object get(int i, String key) {
        var a = get(key);
        if (a == null) {
            return null;
        }
        return a.get(i);
    }

    public Object put(int i, String key, String val) {
        var a = get(key);
        if (a == null) {
            return null;
        }
        return a.set(i, val);
    }

    public ArrayList<Object> getArrayByKey(String key) {
        return get(key);
    }

    public List<Object> getMatchingFields(Object keyToMatch, Object valToMatch, Object targetKey) {
        var results = new ArrayList<Object>();
        var valsToMatch = get(keyToMatch);
        var targetsToReturn = get(targetKey);
        if (valsToMatch == null || targetsToReturn == null) {
            return results;
        }

        var vals = valsToMatch.iterator();
        var trgts = targetsToReturn.iterator();
        while (vals.hasNext() && trgts.hasNext()) {
            var match = vals.next();
            var trgt = trgts.next();
            if (valToMatch.equals(match)) {
                results.add(trgt);
            }
        }
        return results;
    }
}
