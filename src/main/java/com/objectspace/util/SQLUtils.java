/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

/**
 * SQLUtils - Mapping utilities for SQL operations.
 *
 * @author Tim Fitzgerald
 */
public class SQLUtils {

    private SQLUtils() {
    }

    public static void setObject(PreparedStatement ps, int parameterIndex, Object object)
            throws IOException, SQLException {
        try (var bout = new ByteArrayOutputStream();
             var oout = new ObjectOutputStream(bout)) {
            oout.writeObject(object);
            oout.flush();
            var bin = new ByteArrayInputStream(bout.toByteArray());
            ps.setBinaryStream(parameterIndex, bin, bin.available());
        }
    }

    public static Object getObject(ResultSet rs, int parameterIndex)
            throws ClassNotFoundException, IOException, SQLException {
        try (var oin = new ObjectInputStream(rs.getBinaryStream(parameterIndex))) {
            return oin.readObject();
        } catch (NullPointerException ex) {
            return null;
        }
    }

    public static String buildArgs(Collection<?> col) {
        return buildArgs("", "", col);
    }

    public static String buildArgs(String prepend, String append, Collection<?> coll) {
        if (coll == null || coll.isEmpty()) {
            return "(" + prepend + append + ")";
        }

        var joiner = new StringJoiner(", ", "(" + prepend, append + ")");
        for (var obj : coll) {
            if (obj instanceof String s) {
                joiner.add("'" + s + "'");
            } else {
                joiner.add(String.valueOf(obj));
            }
        }
        return joiner.toString();
    }

    public static List<Map<String, Object>> resultSetAsMaps(ResultSet res) throws SQLException {
        var results = new ArrayList<Map<String, Object>>();
        if (res == null) return results;

        var meta = res.getMetaData();
        int cols = meta.getColumnCount();

        while (res.next()) {
            var record = new HashMap<String, Object>();
            for (var i = 1; i <= cols; i++) {
                var key = meta.getColumnLabel(i);
                Object value;
                try {
                    value = res.getObject(i);
                } catch (Exception e) {
                    value = null;
                }
                record.put(key, value != null ? value : "");
            }
            results.add(record);
        }
        return results;
    }
}
