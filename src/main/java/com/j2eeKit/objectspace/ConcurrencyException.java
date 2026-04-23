/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

import com.j2eeKit.util.GenException;

/**
 * ConcurrencyException - Version mismatch occurred on persistent update.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
public class ConcurrencyException extends GenException
{
  private final String message;

  public ConcurrencyException()
  {
    this.message = "ConcurrencyException";
  }

  public ConcurrencyException(String space,
      String key, int version1, int version2)
  {
    this.message = "ConcurrencyException(" + space + "," + key + ")"
        + version1 + "," + version2;
  }

  @Override
  public String getMessage()
  {
    return message;
  }

  @Override
  public String toString()
  {
    return message;
  }
}
