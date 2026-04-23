package com.objectspace.util;

import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * TestConnection - Simple JDBC connectivity test utility.
 */
public class TestConnection {

    static final String oraURL = "jdbc:oracle:thin:@dev1:1521:XE";
    static final String msURL = "jdbc:microsoft:sqlserver://172.17.35.212:1433;databasename=wtEditorialProd";
    static final String oraSql = "select * from dual";
    static final String msSql = "select * from tbHSFQItem";

    public static void main(String[] args) {
        doTest(oraURL, "system", "admin");
    }

    public static void doTest(String url, String login, String passwd) {
        try (var con = login == null
                ? DriverManager.getConnection(url)
                : DriverManager.getConnection(url, login, passwd);
             var s = con.createStatement()) {

            s.execute(oraSql);
            System.out.println("Success:" + url);
        } catch (SQLException e) {
            Logger.error("Connection test failed for " + url, e);
        }
    }
}
