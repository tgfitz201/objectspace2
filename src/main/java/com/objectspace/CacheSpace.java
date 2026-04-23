/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.objectspace.beans.SerializableBean;
import com.objectspace.util.PropUtils;

/**
 * CacheSpace - Implementation of the ObjectSpace layer over a Caffeine cache.
 *
 * Provides:
 * - Type Safe Caching
 * - Object Id generation
 * - Object Versioning
 * - Object timeStamping
 * - Automated query from cache and database via query string
 * - Optimistic locking and Transactional Persistence
 * - Cache sizing by type
 * - Single Cache/Table Object Persistence Mapping
 * - Object coalescing and real time data caching
 *
 * @author Tim Fitzgerald
 * @version 4.0
 * @see SerializableBean
 */
public class CacheSpace<T extends SerializableBean>
    extends AbstractObjectSpace<T>
{
  private static final Logger log = LoggerFactory.getLogger(CacheSpace.class);

  /*****************************************************************************
   * CacheSpace Attributes
   ****************************************************************************/
  protected Cache<String, T> cache;

  /*****************************************************************************
   * Methods For: ObjectSpace Creation
   ****************************************************************************/
  public CacheSpace()
  {
    super();
  }

  public CacheSpace(Class<?> type, String spaceName)
  {
    super();
    init(type, spaceName);
  }

  public void init(Class<?> type, String spaceName)
  {
    setType(type);
    var p = PropUtils.getFromKey("CacheSpace");
    if (p == null) p = new Properties();
    super.setCacheName(spaceName);
    super.setMaxCacheSize(PropUtils.getInt(getCacheName() + ".maxSize", 1000, p));
    super.setIndexNames(PropUtils.getList(getCacheName() + ".indexNames", indexNames, p));
    super.setEnableEvents(PropUtils.getBoolean(getCacheName() + ".enableEvents", false, p));
    super.setPersistent(PropUtils.getBoolean(getCacheName() + ".isPersistent", false, p));
    super.setRealtime(PropUtils.getBoolean(getCacheName() + ".isRealTime", false, p));
    super.setTransactional(PropUtils.getBoolean(getCacheName() + ".isTransactional", false, p));

    cache = Caffeine.newBuilder()
        .maximumSize(getMaxCacheSize())
        .build();
  }

  /*****************************************************************************
   * Methods For: ObjectSpace create, read, update, delete
   ****************************************************************************/
  public T create(T sb) { return create(sb, 0); }

  public T create(T sb, int expirationTimeMillis) throws PersistException
  {
    if (sb == null)
      return null;
    var aKey = sb.getKey();
    if (aKey == null)
      return null;
    if (cache.getIfPresent(aKey) != null)
      error("CacheSpace.create", getCacheName(), aKey, new PersistException(
          "CacheSpace.create: name found" + aKey));
    doUpdate(sb, SpaceEvent.CreateAction, expirationTimeMillis);
    return sb;
  }

  public T read(String aKey)
  {
    if (aKey == null || aKey.isEmpty())
      return null;
    return getFromCache(aKey);
  }

  /**
   * readForUpdate - read a clone of what is in
   * the cache for update purposes. This does not
   * interfere with other threads.
   *
   * @param aKey the key
   * @param lock whether to lock (no-op in Caffeine; kept for API compatibility)
   * @return the bean clone
   */
  @SuppressWarnings("unchecked")
  public T readForUpdate(String aKey, boolean lock)
  {
    // Caffeine does not support explicit locking; callers should use
    // external synchronization if needed.
    T anObj = read(aKey);
    if (anObj != null)
    {
      anObj = (T) anObj.clone();
    }
    return anObj;
  }

  public void unlock(String aKey)
  {
    // No-op: Caffeine does not support explicit lock/unlock.
  }

  public T update(T anUpdate) { return update(anUpdate, 0); }

  @SuppressWarnings("unchecked")
  public T update(T anUpdate, int expirationTimeMillis)
      throws PersistException, ConcurrencyException
  {
    if (anUpdate == null)
      return null;
    var aKey = anUpdate.getKey();
    if (aKey == null)
      return null;
    if (anUpdate.getVersionId() == 0)
      return create(anUpdate);
    T sb = read(aKey);

    // Check and Update Version
    int objVersion = sb.getVersionId();
    int updateVersion = anUpdate.getVersionId();
    if (objVersion != updateVersion)
      error("CacheSpace.update", getCacheName(), aKey, new ConcurrencyException(
          getCacheName(), aKey, objVersion, updateVersion));

    doUpdate(anUpdate, SpaceEvent.UpdateAction, expirationTimeMillis);
    return anUpdate;
  }

  public T delete(String aKey) throws PersistException
  {
    if (aKey == null)
      return null;
    T sb = read(aKey);
    if (sb == null) return null;

    // Remove From Cache
    this.doUpdate(sb, SpaceEvent.RemoveAction, 0);

    return sb;
  }

  public T delete(T dObj)
      throws PersistException, ConcurrencyException
  {
    if (dObj == null) return null;

    var aKey = dObj.getKey();
    T anObj = cache.getIfPresent(aKey);
    if (anObj == null)
      error("CacheSpace.remove", getCacheName(), aKey, new PersistException(
          "object not found"));

    // Check and Update Version
    int objVersion = anObj.getVersionId();
    int updateVersion = dObj.getVersionId();
    if (objVersion != updateVersion)
      error("CacheSpace.remove", getCacheName(), aKey, new ConcurrencyException(
          getCacheName(), aKey, objVersion, updateVersion));

    // Remove From Cache
    this.doUpdate(anObj, SpaceEvent.RemoveAction, 0);
    return anObj;
  }

  @SuppressWarnings("unchecked")
  protected synchronized T doUpdate(T sb,
      String actionType, int expirationTimeMillis)
  {
    removeFromCache(sb.getKey());

    if (SpaceEvent.RemoveAction.equals(actionType))
    {
      queueEvent(sb, SpaceEvent.RemoveAction);
    }
    else if (SpaceEvent.CreateAction.equals(actionType))
    {
      sb.setVersionId(1);
      sb.setLastMod(Timestamp.from(Instant.now()));
      cache.put(sb.getKey(), sb);
      queueEvent(sb, SpaceEvent.CreateAction);
    }
    else if (SpaceEvent.UpdateAction.equals(actionType))
    {
      sb.setVersionId(sb.getVersionId() + 1);
      sb.setLastMod(Timestamp.from(Instant.now()));
      cache.put(sb.getKey(), sb);
      queueEvent(sb, SpaceEvent.UpdateAction);
    }
    return sb;
  }

  public void cacheAll(Collection<T> aCol)
  {
    if (cache == null)
      return;
    var buffer = new HashMap<String, T>();
    for (T anObj : aCol)
    {
      buffer.put(anObj.getKey(), anObj);
    }
    cache.putAll(buffer);
  }

  public Set<String> getKeys()
  {
    return cache.asMap().keySet();
  }

  /*****************************************************************************
   * Methods For: Persistent Object Lookup and Modification
   ****************************************************************************/

  public void createIndices()
  {
    // Index management is not applicable to Caffeine cache.
    // Indices should be managed at the persistence layer if needed.
    log.debug("createIndices called for cache '{}' - no-op with Caffeine", getCacheName());
  }

  public ArrayList<String> getKeys(String aQuery)
  {
    return null;
  }

  public Cache<String, T> getCache() { return cache; }

  /**
   * query - Query the collection and return a new Collection containing the
   * contents of the query.
   */
  public ArrayList<T> query(String aQuery)
  {
    return queryFromCache(aQuery);
  }

  /**
   * queryFromCache - Query only objects that are currently in the cache
   */
  @SuppressWarnings("unchecked")
  public ArrayList<T> queryFromCache(String aQuery)
  {
    ArrayList<T> queryResults = null;

    log.trace("CacheSpace.queryFromCache({}): {}", getCacheName(), aQuery);

    try
    {
      var keys = getKeys(aQuery);
      queryResults = new ArrayList<>(keys.size());
      for (var key : keys)
      {
        T anObj = read(key);
        if (anObj != null)
          queryResults.add(anObj);
      }
    }
    catch (Exception e)
    {
      log.error("CacheSpace.queryFromCache({}): {}", getCacheName(), aQuery, e);
      throw new PersistException("ObjectSpace.queryFromCache(" + getCacheName()
          + "):" + aQuery, e);
    }
    return queryResults;
  }

  /*****************************************************************************
   * Methods For: Caching and Synchronization
   ****************************************************************************/
  public void clear()
  {
    this.cache.invalidateAll();
  }

  public void cacheAll()
  {
    cacheAll(query(""));
  }

  /*****************************************************************************
   * Methods For: Cache Manipulation
   ****************************************************************************/
  protected synchronized void cache(T sb)
  {
    if (cache != null && sb != null)
      cache.put(sb.getKey(), sb);
  }

  protected synchronized T getFromCache(String aKey)
  {
    if (aKey != null && cache != null)
      return cache.getIfPresent(aKey);
    return null;
  }

  public synchronized SerializableBean removeFromCache(String aKey)
  {
    if (aKey != null && cache != null)
    {
      T value = cache.getIfPresent(aKey);
      cache.invalidate(aKey);
      return value;
    }
    return null;
  }

  @Override
  public ArrayList<T> queryFromDatabase(String sql)
  {
    // TODO Auto-generated method stub
    return null;
  }
}
