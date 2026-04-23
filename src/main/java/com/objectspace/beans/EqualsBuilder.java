package com.objectspace.beans;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * EqualsBuilder - Reflection based superclass equals method
 *
 * Adapted from Apache code for generic SerializableBean equals method
 * based on Reflection (see attached ApacheLicense.txt)
 *
 * @author Tim Fitzgerald
 */
public class EqualsBuilder {

  private boolean isEquals;

  public EqualsBuilder() {
    super();
    isEquals = true;
  }

  public static boolean reflectionEquals(Object lhs, Object rhs) {
    return reflectionEquals(lhs, rhs, false, null);
  }

  public static boolean reflectionEquals(Object lhs, Object rhs,
      boolean testTransients) {
    return reflectionEquals(lhs, rhs, testTransients, null);
  }

  public static boolean reflectionEquals(Object lhs, Object rhs,
      boolean testTransients, Class<?> reflectUpToClass) {
    if (lhs == rhs)
      return true;
    if (lhs == null || rhs == null)
      return false;
    Class<?> lhsClass = lhs.getClass();
    Class<?> rhsClass = rhs.getClass();
    Class<?> testClass;
    if (lhsClass.isInstance(rhs)) {
      testClass = lhsClass;
      if (!rhsClass.isInstance(lhs))
        testClass = rhsClass;
    } else if (rhsClass.isInstance(lhs)) {
      testClass = rhsClass;
      if (!lhsClass.isInstance(rhs))
        testClass = lhsClass;
    } else {
      return false;
    }
    var equalsBuilder = new EqualsBuilder();
    try {
      reflectionAppend(lhs, rhs, testClass, equalsBuilder, testTransients);
      while (testClass.getSuperclass() != null
          && testClass != reflectUpToClass) {
        testClass = testClass.getSuperclass();
        reflectionAppend(lhs, rhs, testClass, equalsBuilder, testTransients);
      }
    } catch (IllegalArgumentException e) {
      return false;
    }
    return equalsBuilder.isEquals();
  }

  private static void reflectionAppend(Object lhs, Object rhs, Class<?> clazz,
      EqualsBuilder builder, boolean useTransients) {
    Field[] fields = clazz.getDeclaredFields();
    AccessibleObject.setAccessible(fields, true);
    for (int i = 0; i < fields.length && builder.isEquals; i++) {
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

  public EqualsBuilder appendSuper(boolean superEquals) {
    if (!isEquals)
      return this;
    isEquals = superEquals;
    return this;
  }

  public EqualsBuilder append(Object lhs, Object rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    Class<?> lhsClass = lhs.getClass();
    if (!lhsClass.isArray()) {
      isEquals = lhs.equals(rhs);
    } else if (lhs instanceof long[] arr) {
      append(arr, (long[]) rhs);
    } else if (lhs instanceof int[] arr) {
      append(arr, (int[]) rhs);
    } else if (lhs instanceof short[] arr) {
      append(arr, (short[]) rhs);
    } else if (lhs instanceof char[] arr) {
      append(arr, (char[]) rhs);
    } else if (lhs instanceof byte[] arr) {
      append(arr, (byte[]) rhs);
    } else if (lhs instanceof double[] arr) {
      append(arr, (double[]) rhs);
    } else if (lhs instanceof float[] arr) {
      append(arr, (float[]) rhs);
    } else if (lhs instanceof boolean[] arr) {
      append(arr, (boolean[]) rhs);
    } else {
      append((Object[]) lhs, (Object[]) rhs);
    }
    return this;
  }

  public EqualsBuilder append(long lhs, long rhs) {
    if (!isEquals)
      return this;
    isEquals = (lhs == rhs);
    return this;
  }

  public EqualsBuilder append(int lhs, int rhs) {
    if (!isEquals)
      return this;
    isEquals = (lhs == rhs);
    return this;
  }

  public EqualsBuilder append(short lhs, short rhs) {
    if (!isEquals)
      return this;
    isEquals = (lhs == rhs);
    return this;
  }

  public EqualsBuilder append(char lhs, char rhs) {
    if (!isEquals)
      return this;
    isEquals = (lhs == rhs);
    return this;
  }

  public EqualsBuilder append(byte lhs, byte rhs) {
    if (!isEquals)
      return this;
    isEquals = (lhs == rhs);
    return this;
  }

  public EqualsBuilder append(double lhs, double rhs) {
    if (!isEquals)
      return this;
    return append(Double.doubleToLongBits(lhs), Double.doubleToLongBits(rhs));
  }

  public EqualsBuilder append(float lhs, float rhs) {
    if (!isEquals)
      return this;
    return append(Float.floatToIntBits(lhs), Float.floatToIntBits(rhs));
  }

  public EqualsBuilder append(boolean lhs, boolean rhs) {
    if (!isEquals)
      return this;
    isEquals = (lhs == rhs);
    return this;
  }

  public EqualsBuilder append(Object[] lhs, Object[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i) {
      if (!lhs[i].getClass().isInstance(rhs[i])) {
        isEquals = false;
        break;
      }
      append(lhs[i], rhs[i]);
    }
    return this;
  }

  public EqualsBuilder append(long[] lhs, long[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(int[] lhs, int[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(short[] lhs, short[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(char[] lhs, char[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(byte[] lhs, byte[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(double[] lhs, double[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(float[] lhs, float[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public EqualsBuilder append(boolean[] lhs, boolean[] rhs) {
    if (!isEquals)
      return this;
    if (lhs == rhs)
      return this;
    if (lhs == null || rhs == null) {
      isEquals = false;
      return this;
    }
    if (lhs.length != rhs.length) {
      isEquals = false;
      return this;
    }
    for (int i = 0; i < lhs.length && isEquals; ++i)
      append(lhs[i], rhs[i]);
    return this;
  }

  public boolean isEquals() {
    return isEquals;
  }
}
