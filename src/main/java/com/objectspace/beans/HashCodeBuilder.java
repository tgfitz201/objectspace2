package com.objectspace.beans;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * HashCodeBuilder - Reflection based superclass hashcode method
 *
 * Adapted from Apache code (HashCodeBuilder) for generic
 * SerializableBean hashcode method based on Reflection (see attached
 * ApacheLicense.txt)
 *
 * @author Tim Fitzgerald
 */
public class HashCodeBuilder {

  private final int iConstant;
  private int iTotal = 0;

  public HashCodeBuilder() {
    super();
    iConstant = 37;
    iTotal = 17;
  }

  public HashCodeBuilder(int initialNonZeroOddNumber,
      int multiplierNonZeroOddNumber) {
    super();
    if (initialNonZeroOddNumber == 0)
      throw new IllegalArgumentException(
          "HashCodeBuilder requires a non zero initial value");
    if (initialNonZeroOddNumber % 2 == 0)
      throw new IllegalArgumentException(
          "HashCodeBuilder requires an odd initial value");
    if (multiplierNonZeroOddNumber == 0)
      throw new IllegalArgumentException(
          "HashCodeBuilder requires a non zero multiplier");
    if (multiplierNonZeroOddNumber % 2 == 0)
      throw new IllegalArgumentException(
          "HashCodeBuilder requires an odd multiplier");
    iConstant = multiplierNonZeroOddNumber;
    iTotal = initialNonZeroOddNumber;
  }

  public static int reflectionHashCode(Object object) {
    return reflectionHashCode(17, 37, object, false, null);
  }

  public static int reflectionHashCode(Object object, boolean testTransients) {
    return reflectionHashCode(17, 37, object, testTransients, null);
  }

  public static int reflectionHashCode(int initialNonZeroOddNumber,
      int multiplierNonZeroOddNumber, Object object) {
    return reflectionHashCode(initialNonZeroOddNumber,
        multiplierNonZeroOddNumber, object, false, null);
  }

  public static int reflectionHashCode(int initialNonZeroOddNumber,
      int multiplierNonZeroOddNumber, Object object, boolean testTransients) {
    return reflectionHashCode(initialNonZeroOddNumber,
        multiplierNonZeroOddNumber, object, testTransients, null);
  }

  public static int reflectionHashCode(int initialNonZeroOddNumber,
      int multiplierNonZeroOddNumber, Object object, boolean testTransients,
      Class<?> reflectUpToClass) {

    if (object == null)
      throw new IllegalArgumentException(
          "The object to build a hash code for must not be null");
    var builder = new HashCodeBuilder(initialNonZeroOddNumber,
        multiplierNonZeroOddNumber);
    Class<?> clazz = object.getClass();
    reflectionAppend(object, clazz, builder, testTransients);
    while (clazz.getSuperclass() != null && clazz != reflectUpToClass) {
      clazz = clazz.getSuperclass();
      reflectionAppend(object, clazz, builder, testTransients);
    }
    return builder.toHashCode();
  }

  private static void reflectionAppend(Object object, Class<?> clazz,
      HashCodeBuilder builder, boolean useTransients) {
    Field[] fields = clazz.getDeclaredFields();
    AccessibleObject.setAccessible(fields, true);
    for (var f : fields) {
      if (!f.getName().contains("$")
          && (useTransients || !Modifier.isTransient(f.getModifiers()))
          && !Modifier.isStatic(f.getModifiers())) {
        try {
          builder.append(f.get(object));
        } catch (IllegalAccessException e) {
          throw new InternalError("Unexpected IllegalAccessException");
        }
      }
    }
  }

  public HashCodeBuilder appendSuper(int superHashCode) {
    iTotal = iTotal * iConstant + superHashCode;
    return this;
  }

  public HashCodeBuilder append(Object object) {
    if (object == null) {
      iTotal = iTotal * iConstant;
    } else if (!object.getClass().isArray()) {
      iTotal = iTotal * iConstant + object.hashCode();
    } else if (object instanceof long[] arr) {
      append(arr);
    } else if (object instanceof int[] arr) {
      append(arr);
    } else if (object instanceof short[] arr) {
      append(arr);
    } else if (object instanceof char[] arr) {
      append(arr);
    } else if (object instanceof byte[] arr) {
      append(arr);
    } else if (object instanceof double[] arr) {
      append(arr);
    } else if (object instanceof float[] arr) {
      append(arr);
    } else if (object instanceof boolean[] arr) {
      append(arr);
    } else {
      append((Object[]) object);
    }
    return this;
  }

  public HashCodeBuilder append(long value) {
    iTotal = iTotal * iConstant + ((int) (value ^ (value >> 32)));
    return this;
  }

  public HashCodeBuilder append(int value) {
    iTotal = iTotal * iConstant + value;
    return this;
  }

  public HashCodeBuilder append(short value) {
    iTotal = iTotal * iConstant + value;
    return this;
  }

  public HashCodeBuilder append(char value) {
    iTotal = iTotal * iConstant + value;
    return this;
  }

  public HashCodeBuilder append(byte value) {
    iTotal = iTotal * iConstant + value;
    return this;
  }

  public HashCodeBuilder append(double value) {
    return append(Double.doubleToLongBits(value));
  }

  public HashCodeBuilder append(float value) {
    iTotal = iTotal * iConstant + Float.floatToIntBits(value);
    return this;
  }

  public HashCodeBuilder append(boolean value) {
    iTotal = iTotal * iConstant + (value ? 0 : 1);
    return this;
  }

  public HashCodeBuilder append(Object[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(long[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(int[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(short[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(char[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(byte[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(double[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(float[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public HashCodeBuilder append(boolean[] array) {
    if (array == null)
      iTotal = iTotal * iConstant;
    else
      for (var element : array) append(element);
    return this;
  }

  public int toHashCode() {
    return iTotal;
  }
}
