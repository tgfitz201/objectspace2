/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.beans.SerializableBean;
import com.objectspace.model.EventModel;
import com.objectspace.sqlengine.SQLEngine;
import com.objectspace.sqlschema.ClassSchema;
import com.objectspace.util.PropUtils;
import com.objectspace.util.SizedCache;

/**
 * ObjectSpace - SQL Implementation of coherent java to database transaction
 * cache.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 * @see SerializableBean
 */
public class ObjectSpace extends EventModel<SpaceEvent>
{
  private static final Logger log = LoggerFactory.getLogger(ObjectSpace.class);

  /*****************************************************************************
   * ObjectSpaceMap Reference methods
   ****************************************************************************/
  static ObjectSpaceMap spaceMap;

  static void setSpaceMap(ObjectSpaceMap sm)
  {
    spaceMap = sm;
  }

  static ObjectSpaceMap getSpaceMap()
  {
    return spaceMap;
  }

  static ObjectSpace get(String name)
  {
    return spaceMap.getSpace(name);
  }

  /*****************************************************************************
   * ObjectSpace Attributes
   ****************************************************************************/
  protected ClassSchema classSchema;
  protected SizedCache cache;
  protected int cacheSize = 0;
  protected int maxQuery = 1000;

  /*****************************************************************************
   * Methods For: ObjectSpace Creation
   ****************************************************************************/
  public ObjectSpace()
  {
    super();
  }

  public static ClassSchema createSchema(String name, String engine)
  {
    var classSchema = new ClassSchema(name, engine);
    classSchema.dropSchema();
    classSchema.createSchema();
    return classSchema;
  }

  public void init(String name, String engine)
  {
    var p = PropUtils.getFromKey(engine);
    classSchema = new ClassSchema(name, engine);
    var sql = SQLEngine.get(engine);
    classSchema.initSchema();

    cacheSize = PropUtils.getint(getName() + ".cacheSize", 0, p);
    maxQuery = PropUtils.getint(getName() + ".maxQuery", 1000, p);
    if (cacheSize > 0)
    {
      cache = new SizedCache();
      cache.setSize(cacheSize);
    }
  }

  /*****************************************************************************
   * Methods For: ObjectSpace create, read, update, delete
   ****************************************************************************/
  public SerializableBean create(SerializableBean sb) throws PersistException
  {
    if (sb == null)
      return null;
    var aKey = sb.getKey();
    if (aKey == null)
      return null;
    if (read(aKey) != null)
      error("ObjectSpace.create", getName(), aKey, new PersistException(
          "ObjectSpace.create: name found" + aKey));
    doUpdate(sb, SpaceEvent.CreateAction);
    return sb;
  }

  public SerializableBean read(String aKey)
  {
    if (aKey == null || aKey.isEmpty())
      return null;
    var sb = getFromCache(aKey);
    if (sb == null)
    {
      sb = (SerializableBean) classSchema.readObject(aKey);
      if (sb != null)
        cache(sb);
    }
    return sb;
  }

  /**
   * readForUpdate - read a clone of what is in
   * the cache for update purposes. This does not
   * interfere with other threads.
   *
   * @param aKey the key
   * @return SerializableBean the bean
   */
  public SerializableBean readForUpdate(String aKey)
  {
    return null;
    // .cloneWithoutRefs(doRead(aKey));
  }

  public SerializableBean update(SerializableBean anUpdate)
      throws PersistException, ConcurrencyException
  {
    if (anUpdate == null)
      return null;
    var aKey = anUpdate.getKey();
    if (aKey == null)
      return null;
    if (anUpdate.getVersionId() == 0)
      return create(anUpdate);
    var sb = read(aKey);

    // Check and Update Version
    int objVersion = sb.getVersionId();
    int updateVersion = anUpdate.getVersionId();
    if (objVersion != updateVersion)
      error("ObjectSpace.update", getName(), aKey, new ConcurrencyException(
          getName(), aKey, objVersion, updateVersion));

    doUpdate(anUpdate, SpaceEvent.UpdateAction);
    return anUpdate;
  }

  public SerializableBean delete(String aKey) throws PersistException
  {
    log.trace("ObjectSpace.remove({}, {})", getName(), aKey);
    if (aKey == null)
      return null;
    var sb = read(aKey);
    return delete(sb);
  }

  public SerializableBean delete(SerializableBean anUpdate)
      throws PersistException, ConcurrencyException
  {
    var aKey = anUpdate.getKey();
    var anObj = (SerializableBean) classSchema.readObject(aKey);
    if (anObj == null)
      error("ObjectSpace.remove", getName(), aKey, new PersistException(
          "object not found"));

    // Check and Update Version
    int objVersion = anObj.getVersionId();
    int updateVersion = anUpdate.getVersionId();
    if (objVersion != updateVersion)
      error("ObjectSpace.remove", getName(), aKey, new ConcurrencyException(
          getName(), aKey, objVersion, updateVersion));

    // Remove From Database and Cache
    this.doUpdate(anObj, SpaceEvent.RemoveAction);
    return anObj;
  }

  protected synchronized SerializableBean doUpdate(SerializableBean sb,
      String actionType)
  {
    removeFromCache(sb.getKey());
    classSchema.deleteObject(sb.getKey());

    if (SpaceEvent.RemoveAction.equals(actionType))
    {
      queueEvent(sb, SpaceEvent.RemoveAction);
    }
    else if (SpaceEvent.CreateAction.equals(actionType))
    {
      sb.setVersionId(1);
      sb.setLastMod(Timestamp.from(Instant.now()));
      sb = (SerializableBean) classSchema.writeObject(sb);
      queueEvent(sb, SpaceEvent.CreateAction);
    }
    else if (SpaceEvent.UpdateAction.equals(actionType))
    {
      sb.setVersionId(sb.getVersionId() + 1);
      sb.setLastMod(Timestamp.from(Instant.now()));
      sb = (SerializableBean) classSchema.writeObject(sb);
      queueEvent(sb, SpaceEvent.UpdateAction);
    }
    return sb;
  }

  protected void queueEvent(SerializableBean sb, String anAction)
  {
    var anEvent = new SpaceEvent(this.getName(), anAction, sb);
    classSchema.getEngine().getSessionWriteSet().add(anEvent);
    notifyListeners(anEvent);
  }

  /*****************************************************************************
   * Methods For: Cache Management
   ****************************************************************************/
  protected synchronized void cache(SerializableBean sb)
  {
    if (cache != null && sb != null)
      cache.put(sb.getKey(), sb);
  }

  protected synchronized SerializableBean getFromCache(String aKey)
  {
    if (aKey != null && cache != null)
      return (SerializableBean) cache.get(aKey);
    return null;
  }

  public synchronized SerializableBean removeFromCache(String aKey)
  {
    if (aKey != null && cache != null)
      return (SerializableBean) cache.remove(aKey);
    return null;
  }

  public void cacheAll(Collection<?> aCol)
  {
    if (cache == null)
      return;
    for (var item : aCol)
      cache((SerializableBean) item);
  }

  /*****************************************************************************
   * Methods For: Persistent Object Lookup and Modification
   ****************************************************************************/

  @SuppressWarnings("unchecked")
  public ArrayList<String> getKeys()
  {
    return (ArrayList<String>)(ArrayList<?>) classSchema.getKeys("");
  }

  @SuppressWarnings("unchecked")
  public ArrayList<String> getKeys(String aQuery)
  {
    return (ArrayList<String>)(ArrayList<?>) classSchema.getKeys(aQuery);
  }

  /**
   * query - Query the collection and return a new Collection containing the
   * contents of the query.
   */
  public ArrayList<?> query(String aQuery)
  {
    return queryFromCache(aQuery);
  }

  /**
   * queryFromCache - Query only objects that are currently in the cache
   */
  public ArrayList<?> queryFromCache(String aQuery)
  {
    ArrayList<Object> queryResults = null;

    log.trace("ObjectSpace.queryFromCache({}): {}", getName(), aQuery);

    try
    {
      var keys = getKeys(aQuery);
      queryResults = new ArrayList<>(keys.size());
      for (var key : keys)
      {
        var anObj = read(key);
        if (anObj != null)
          queryResults.add(anObj);
      }
    }
    catch (Exception e)
    {
      log.error("ObjectSpace.queryFromCache({}): {}", getName(), aQuery, e);
      throw new PersistException("ObjectSpace.queryFromCache(" + getName()
          + "):" + aQuery, e);
    }
    return queryResults;
  }

  /*****************************************************************************
   * Methods For: Caching and Synchronization
   ****************************************************************************/
  public void clearCache()
  {
    this.cache.clear();
  }

  public void cacheAll()
  {
    cacheAll(query(""));
  }

  /*****************************************************************************
   * Methods For: Get Attributes
   ****************************************************************************/
  public String getName()
  {
    return classSchema.getName();
  }

  public String getClassName()
  {
    return classSchema.getClassName();
  }

  public ArrayList<String> getIndexes()
  {
    return classSchema.getIndexes();
  }

  public Class<?> getSchemaClass()
  {
    return classSchema.getSchemaClass();
  }

  /**
   * trace, info, and error logging
   */
  public void trace(String op, String space, String args)
  {
    log.trace("TRACE:{}({}): {{{}}}", op, space, args);
  }

  public void error(String op, String space, String args, RuntimeException e)
      throws RuntimeException
  {
    var msg = "ERROR:" + op + "(" + space + "):{" + args + "}:" + e.getMessage();
    log.error(msg, e);
    throw e;
  }
}
