/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

/**
 * PersistException - Exception wrapper for any exceptions occurring
 * in the Persistence layer.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
public class PersistException extends RuntimeException
{
  private int errorCode;
  private final String message;
  private final Exception exception;

  public PersistException()
  {
    this.message = null;
    this.exception = null;
  }

  public PersistException(String aMsg)
  {
    this.message = aMsg;
    this.exception = null;
  }

  public PersistException(String aMsg, Exception anException)
  {
    super(aMsg, anException);
    this.message = aMsg;
    this.exception = anException;
  }

  public void setErrorCode(int aValue) { errorCode = aValue; }
  public int getErrorCode() { return errorCode; }

  @Override
  public String getMessage()
  {
    return "PersistException:" + message;
  }

  @Override
  public String toString()
  {
    var out = "PersistException:" + message;
    if (exception != null)
      out = out + ":" + exception.toString();
    return out;
  }
}
