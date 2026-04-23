/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

/**
 * StringUtils - String manipulation utilities.
 *
 * @author Tim Fitzgerald
 */
public abstract class StringUtils {

    /**
     * Returns the next index of a character from the chars string.
     */
    public static int indexFrom(String s, String chars) {
        for (var i = 0; i < s.length(); i++) {
            if (chars.indexOf(s.charAt(i)) >= 0) return i;
        }
        return -1;
    }

    /**
     * Equivalent of Perl s1 =~ s/s2/s3/g;
     */
    public static String substitute(String s1, String s2, String s3) {
        return s1.replace(s2, s3);
    }

    /**
     * Case-insensitive global substitution.
     */
    public static String caseInsensitiveSubstitute(String s1, String s2, String s3) {
        return s1.replaceAll("(?i)" + java.util.regex.Pattern.quote(s2), java.util.regex.Matcher.quoteReplacement(s3));
    }

    /**
     * Strips all whitespace out of the passed String.
     */
    public static String removeWhitespace(String s) {
        var sb = new StringBuilder(s.length());
        for (var i = 0; i < s.length(); i++) {
            if (!Character.isWhitespace(s.charAt(i))) {
                sb.append(s.charAt(i));
            }
        }
        return sb.toString();
    }

    /**
     * Flattens a string by removing line separators.
     */
    public static String flatten(String s) {
        var sb = new StringBuilder(s.length());
        for (var i = 0; i < s.length(); i++) {
            if (s.charAt(i) != Character.LINE_SEPARATOR) {
                sb.append(s.charAt(i));
            }
        }
        return sb.toString();
    }

    /**
     * Converts a camelCase string to UPPER_SNAKE_CASE (Oracle column style).
     */
    public static String toOracleColumn(String s) {
        var sb = new StringBuilder(s.length() + 4);
        for (var i = 0; i < s.length(); i++) {
            var c = s.charAt(i);
            if (i > 0 && Character.isUpperCase(c) && !Character.isUpperCase(s.charAt(i - 1))) {
                sb.append('_');
            }
            sb.append(c);
        }
        return sb.toString().toUpperCase();
    }

    /**
     * Reads a file and returns its content with lines trimmed and joined by spaces.
     */
    public static String readFromFile(String dir, String name) {
        try {
            return Files.readAllLines(Path.of(dir, name)).stream()
                    .map(String::trim)
                    .collect(Collectors.joining(" "));
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Splits s1 by separator s2.
     */
    public static String[] split(String s1, String s2) {
        var parts = new ArrayList<String>();
        int startIndex = 0;
        int a;
        while ((a = s1.indexOf(s2, startIndex)) != -1) {
            parts.add(s1.substring(startIndex, a));
            startIndex = a + s2.length();
        }
        parts.add(s1.substring(startIndex));
        return parts.toArray(String[]::new);
    }

    /**
     * URL-decode a string (basic plus/newline handling).
     */
    public static String[] URLdecode(String s) {
        var s4 = s.replace("+", " ");
        s4 = s4.replace("%0D%0A", "\n");
        return new String[]{s4};
    }

    /**
     * Returns true if String is null, empty, or a single space.
     */
    public static boolean empty(String s) {
        return s == null || s.isBlank();
    }

    /**
     * Replace substrings within a string.
     */
    public static String replace(String s, String sub, String with) {
        return s.replace(sub, with);
    }

    /**
     * Concatenates a string array into one string.
     */
    public static String concat(String[] concat) {
        return String.join("", concat);
    }

    public static String getAfterLastChar(String source, int aChar) {
        int p = source.lastIndexOf(aChar);
        return source.substring(p + 1);
    }

    public static String getClassBasename(Object anObj) {
        return getAfterLastChar(anObj.getClass().getName(), '.');
    }

    /**
     * Removes a part of a string at the beginning if it matches.
     */
    public static String removeAtStart(String str, String rem) {
        return str.startsWith(rem) ? str.substring(rem.length()) : str;
    }

    /**
     * Removes a part of a string at the end if it matches.
     */
    public static String removeAtEnd(String str, String rem) {
        return str.endsWith(rem) ? str.substring(0, str.lastIndexOf(rem)) : str;
    }

    /**
     * Adds a string part to the end if it doesn't already end with it.
     */
    public static String addAtEnd(String str, String add) {
        return str.endsWith(add) ? str : str + add;
    }

    /**
     * Checks if a string contains another string.
     */
    public static boolean has(String str, String rem) {
        return str.contains(rem);
    }

    /**
     * Checks if a string ends with another string.
     */
    public static boolean hasAtEnd(String str, String rem) {
        return str.endsWith(rem);
    }

    /**
     * Checks if a string starts with another string.
     */
    public static boolean hasAtStart(String str, String rem) {
        return str.startsWith(rem);
    }

    /**
     * Removes everything from the last occurrence of a substring onward.
     */
    public static String removeFromLast(String str, String rem) {
        return str.contains(rem) ? str.substring(0, str.lastIndexOf(rem)) : str;
    }

    /**
     * Replaces all occurrences of oldStr in str with newStr.
     */
    public static String replace1(String str, String oldStr, String newStr) {
        return str.replace(oldStr, newStr);
    }

    /**
     * Escapes specified characters in a string with backslashes.
     */
    public static String escape(String str, String chars) {
        var escapeSet = new HashSet<Character>();
        for (var c : chars.toCharArray()) {
            escapeSet.add(c);
        }

        var buffer = new StringBuilder(str.length() + 16);
        for (var i = 0; i < str.length(); i++) {
            var c = str.charAt(i);
            if (escapeSet.contains(c)) buffer.append('\\');
            buffer.append(c);
        }
        return buffer.toString();
    }

    public static boolean isWhitespace(String value) {
        for (var i = 0; i < value.length(); i++) {
            var c = value.charAt(i);
            if (c < 0x00 || c > 0x20) return false;
        }
        return true;
    }
}
