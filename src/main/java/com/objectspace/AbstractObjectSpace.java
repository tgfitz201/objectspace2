/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2009 All Rights Reserved, See License. */

package com.objectspace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.beans.SerializableBean;
import com.objectspace.model.EventModel;

/**
 * AbstractObjectSpace - Cache interface which may be Transactional,
 * Database Persistent, or Realtime based.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 * @see SerializableBean
 */
public abstract class AbstractObjectSpace<T extends SerializableBean>
    extends EventModel<SpaceEvent>
{
  private static final Logger log = LoggerFactory.getLogger(AbstractObjectSpace.class);

  /*****************************************************************************
   * Generic ObjectSpace Attributes
   ****************************************************************************/
  protected Class<?> type;
  protected String cacheName;
  protected int maxCacheSize = 0;
  ArrayList<String> indexNames = new ArrayList<>();
  boolean isPersistent = false;
  boolean isTransactional = false;
  boolean isRealtime = false;
  boolean enableEvents = false;

  protected static HashMap<String, AbstractObjectSpace<?>> spaces = new HashMap<>();

  /*****************************************************************************
   * Methods For: ObjectSpace Creation
   ****************************************************************************/
  public AbstractObjectSpace()
  {
  }

  /*****************************************************************************
   * Methods For: ObjectSpace create, read, update, delete
   ****************************************************************************/
  public abstract T create(T sb);

  public T create(T sb, int timeInMillis) throws PersistException
  {
    throw new PersistException(
        "AbstractObjectSpace.create with Timer Not Implemented");
  }

  public abstract T read(String aKey);

  /**
   * readForUpdate - read a clone of what is in
   * the cache for update purposes. This does not
   * interfere with other threads unless lock is true.
   *
   * @param aKey the key
   * @param lock whether to lock
   * @return the bean
   */
  public abstract T readForUpdate(String aKey, boolean lock);

  public abstract void unlock(String aKey);

  public abstract T update(T anUpdate);

  public T update(T anUpdate, int expirationTimeMillis)
      throws PersistException, ConcurrencyException
  {
    throw new PersistException(
        "AbstractObjectSpace.update with Timer Not Implemented");
  }

  public abstract T delete(String aKey) throws PersistException;

  public abstract T delete(T dObj)
      throws PersistException, ConcurrencyException;

  public abstract void cacheAll(Collection<T> aCol);

  public abstract Set<?> getKeys();

  /*****************************************************************************
   * Methods For: String based Query
   ****************************************************************************/
  public abstract ArrayList<?> queryFromCache(String aQuery);

  public abstract ArrayList<?> queryFromDatabase(String sql);

  /*****************************************************************************
   * Methods For: Caching and Synchronization
   ****************************************************************************/
  public abstract void clear();

  public abstract void cacheAll();

  /*****************************************************************************
   * Methods For: Event Queue
   ****************************************************************************/
  protected void queueEvent(SerializableBean sb, String anAction)
  {
    if (this.isEnableEvents())
    {
      var anEvent = new SpaceEvent(this.getCacheName(), anAction, sb);
      notifyListeners(anEvent);
    }
  }

  /*****************************************************************************
   * Methods For: Get Attributes
   ****************************************************************************/
  public Class<?> getType()
  {
    return type;
  }

  public void setType(Class<?> type)
  {
    this.type = type;
  }

  public String getCacheName()
  {
    return cacheName;
  }

  public void setCacheName(String cacheName)
  {
    this.cacheName = cacheName;
  }

  public int getMaxCacheSize()
  {
    return maxCacheSize;
  }

  public void setMaxCacheSize(int maxCacheSize)
  {
    this.maxCacheSize = maxCacheSize;
  }

  public ArrayList<String> getIndexNames()
  {
    return indexNames;
  }

  public void setIndexNames(ArrayList<String> indexNames)
  {
    this.indexNames = indexNames;
  }

  public boolean isPersistent()
  {
    return isPersistent;
  }

  public void setPersistent(boolean isPersistent)
  {
    this.isPersistent = isPersistent;
  }

  public boolean isTransactional()
  {
    return isTransactional;
  }

  public void setTransactional(boolean isTransactional)
  {
    this.isTransactional = isTransactional;
  }

  public boolean isRealtime()
  {
    return isRealtime;
  }

  public void setRealtime(boolean isRealtime)
  {
    this.isRealtime = isRealtime;
  }

  public boolean isEnableEvents()
  {
    return enableEvents;
  }

  public void setEnableEvents(boolean enableEvents)
  {
    this.enableEvents = enableEvents;
  }

  /**
   * trace, info, and error logging
   */
  protected void trace(String op, String space, String args)
  {
    log.trace("TRACE:{}({}): {{{}}}", op, space, args);
  }

  protected void error(String op, String space, String args, RuntimeException e)
      throws RuntimeException
  {
    var msg = "ERROR:" + op + "(" + space + "):{" + args + "}:" + e.getMessage();
    log.error(msg, e);
    throw e;
  }
}
