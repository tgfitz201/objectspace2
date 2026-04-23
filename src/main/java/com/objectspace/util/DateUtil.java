/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.Serial;
import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

/**
 * DateUtil - Simple date parsing utilities.
 *
 * @author Tim Fitzgerald
 */
public class DateUtil implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final SimpleDateFormat formatter;
    private SimpleDateFormat yearFormat;
    private SimpleDateFormat monthFormat;
    private SimpleDateFormat dayFormat;
    private final GregorianCalendar gc = new GregorianCalendar();

    public DateUtil(String mask) {
        formatter = new SimpleDateFormat(mask);
    }

    public DateUtil() {
        this("MM/dd/yyyy");
    }

    public long toLong(Date aDate) {
        return aDate.getTime();
    }

    public Date dateFromLong(long time) {
        return new Date(time);
    }

    public long toLong(java.sql.Date aDate) {
        return aDate.getTime();
    }

    public java.sql.Date sqlDateFromLong(long time) {
        return new java.sql.Date(time);
    }

    public String getYear(Date aDate) {
        if (yearFormat == null) yearFormat = new SimpleDateFormat("yyyy");
        return yearFormat.format(aDate);
    }

    public String getMonth(Date aDate) {
        if (monthFormat == null) monthFormat = new SimpleDateFormat("MM");
        return monthFormat.format(aDate);
    }

    public String getDay(Date aDate) {
        if (dayFormat == null) dayFormat = new SimpleDateFormat("dd");
        return dayFormat.format(aDate);
    }

    @Override
    public String toString() {
        return formatter.format(new Date());
    }

    public String toString(Date aDate) {
        return formatter.format(aDate);
    }

    public Date fromString(String date) {
        try {
            return formatter.parse(date);
        } catch (ParseException e) {
            Logger.error("Failed to parse date: " + date, e);
            return null;
        }
    }

    public java.sql.Date fromStringSql(String date) {
        try {
            return new java.sql.Date(formatter.parse(date).getTime());
        } catch (ParseException e) {
            Logger.error("Failed to parse SQL date: " + date, e);
            return null;
        }
    }

    public Date getDate() {
        return new Date();
    }

    public java.sql.Date getSqlDate() {
        return toSql(new Date());
    }

    public java.sql.Date toSql(Date aDate) {
        return new java.sql.Date(aDate.getTime());
    }

    public boolean isHoliday(Date aDate) {
        gc.setTime(aDate);
        var dayOfWeek = gc.get(Calendar.DAY_OF_WEEK);
        return dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY;
    }

    public boolean isMonday(Date aDate) {
        gc.setTime(aDate);
        return gc.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY;
    }

    public Date getPreviousWeekday(Date aDate) {
        gc.setTime(aDate);
        do {
            gc.add(Calendar.DATE, -1);
        } while (isHoliday(gc.getTime()));
        return gc.getTime();
    }

    public Date getNextWeekday(Date aDate) {
        gc.setTime(aDate);
        do {
            gc.add(Calendar.DATE, 1);
        } while (isHoliday(gc.getTime()));
        return gc.getTime();
    }

    public Date getLastWeek(Date aDate) {
        gc.setTime(aDate);
        gc.add(Calendar.DATE, -7);
        while (isHoliday(gc.getTime())) {
            gc.add(Calendar.DATE, -1);
        }
        return new java.sql.Date(gc.getTime().getTime());
    }

    public java.sql.Date getDaysBefore(java.sql.Date aDate, int daysBefore) {
        gc.setTime(aDate);
        gc.add(Calendar.DATE, -daysBefore);
        return new java.sql.Date(gc.getTime().getTime());
    }

    public java.sql.Date getPreviousWeekdaySql(Date aDate) {
        return new java.sql.Date(getPreviousWeekday(aDate).getTime());
    }

    public java.sql.Date getNextWeekdaySql(Date aDate) {
        return new java.sql.Date(getNextWeekday(aDate).getTime());
    }

    public java.sql.Date getPreviousWeekdaySql() {
        return getPreviousWeekdaySql(getSqlDate());
    }
}
