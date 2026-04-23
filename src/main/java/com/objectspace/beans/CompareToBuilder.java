package com.objectspace.beans;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Comparator;

/**
 * CompareToBuilder - Reflection based superclass compare method
 *
 * Adapted from Apache code (CompareToBuilder) for generic
 * SerializableBean compare method based on Reflection (see attached
 * ApacheLicense.txt)
 *
 * @author Tim Fitzgerald
 */
public class CompareToBuilder {

  private int comparison;

  public CompareToBuilder() {
    super();
    comparison = 0;
  }

  public static int reflectionCompare(Object lhs, Object rhs) {
    return reflectionCompare(lhs, rhs, false, null);
  }

  public static int reflectionCompare(Object lhs, Object rhs,
      boolean compareTransients) {
    return reflectionCompare(lhs, rhs, compareTransients, null);
  }

  public static int reflectionCompare(Object lhs, Object rhs,
      boolean compareTransients, Class<?> reflectUpToClass) {
    if (lhs == rhs)
      return 0;
    if (lhs == null || rhs == null)
      throw new NullPointerException();
    Class<?> lhsClazz = lhs.getClass();
    if (!lhsClazz.isInstance(rhs))
      throw new ClassCastException();
    var compareToBuilder = new CompareToBuilder();
    reflectionAppend(lhs, rhs, lhsClazz, compareToBuilder, compareTransients);
    while (lhsClazz.getSuperclass() != null && lhsClazz != reflectUpToClass) {
      lhsClazz = lhsClazz.getSuperclass();
      reflectionAppend(lhs, rhs, lhsClazz, compareToBuilder, compareTransients);
    }
    return compareToBuilder.toComparison();
  }

  private static void reflectionAppend(Object lhs, Object rhs, Class<?> clazz,
      CompareToBuilder builder, boolean useTransients) {
    Field[] fields = clazz.getDeclaredFields();
    AccessibleObject.setAccessible(fields, true);
    for (int i = 0; i < fields.length && builder.comparison == 0; i++) {
      var f = fields[i];
      if (!f.getName().contains("$")
          && (useTransients || !Modifier.isTransient(f.getModifiers()))
          && !Modifier.isStatic(f.getModifiers())) {
        try {
          builder.append(f.get(lhs), f.get(rhs));
        } catch (IllegalAccessException e) {
          throw new InternalError("Unexpected IllegalAccessException");
        }
      }
    }
  }

  public CompareToBuilder appendSuper(int superCompareTo) {
    if (comparison != 0)
      return this;
    comparison = superCompareTo;
    return this;
  }

  public CompareToBuilder append(Object lhs, Object rhs) {
    return append(lhs, rhs, null);
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  public CompareToBuilder append(Object lhs, Object rhs, Comparator<?> comparator) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.getClass().isArray()) {
      if (lhs instanceof long[] arr)
        append(arr, (long[]) rhs);
      else if (lhs instanceof int[] arr)
        append(arr, (int[]) rhs);
      else if (lhs instanceof short[] arr)
        append(arr, (short[]) rhs);
      else if (lhs instanceof char[] arr)
        append(arr, (char[]) rhs);
      else if (lhs instanceof byte[] arr)
        append(arr, (byte[]) rhs);
      else if (lhs instanceof double[] arr)
        append(arr, (double[]) rhs);
      else if (lhs instanceof float[] arr)
        append(arr, (float[]) rhs);
      else if (lhs instanceof boolean[] arr)
        append(arr, (boolean[]) rhs);
      else
        append((Object[]) lhs, (Object[]) rhs, comparator);
    } else if (comparator == null) {
      comparison = ((Comparable) lhs).compareTo(rhs);
    } else {
      comparison = ((Comparator) comparator).compare(lhs, rhs);
    }
    return this;
  }

  public CompareToBuilder append(long lhs, long rhs) {
    if (comparison != 0)
      return this;
    comparison = Long.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(int lhs, int rhs) {
    if (comparison != 0)
      return this;
    comparison = Integer.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(short lhs, short rhs) {
    if (comparison != 0)
      return this;
    comparison = Short.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(char lhs, char rhs) {
    if (comparison != 0)
      return this;
    comparison = Character.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(byte lhs, byte rhs) {
    if (comparison != 0)
      return this;
    comparison = Byte.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(double lhs, double rhs) {
    if (comparison != 0)
      return this;
    comparison = Double.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(float lhs, float rhs) {
    if (comparison != 0)
      return this;
    comparison = Float.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(boolean lhs, boolean rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    comparison = Boolean.compare(lhs, rhs);
    return this;
  }

  public CompareToBuilder append(Object[] lhs, Object[] rhs) {
    return append(lhs, rhs, null);
  }

  public CompareToBuilder append(Object[] lhs, Object[] rhs,
      Comparator<?> comparator) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i], comparator);
    return this;
  }

  public CompareToBuilder append(long[] lhs, long[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(int[] lhs, int[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(short[] lhs, short[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(char[] lhs, char[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(byte[] lhs, byte[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(double[] lhs, double[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(float[] lhs, float[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public CompareToBuilder append(boolean[] lhs, boolean[] rhs) {
    if (comparison != 0)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null) {
      comparison = -1;
      return this;
    }
    if (rhs == null) {
      comparison = +1;
      return this;
    }
    if (lhs.length != rhs.length) {
      comparison = Integer.compare(lhs.length, rhs.length);
      return this;
    }
    for (int i = 0; i < lhs.length && comparison == 0; i++)
      append(lhs[i], rhs[i]);
    return this;
  }

  public int toComparison() {
    return comparison;
  }

  public static int compare(double lhs, double rhs) {
    return Double.compare(lhs, rhs);
  }
}
