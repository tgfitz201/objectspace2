/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.j2eeKit.beans.SerializableBean;
import com.j2eeKit.util.PropUtils;

/**
 * ObjectSpaceMap - Manages all ObjectSpace lookups and operations
 * by space for all sessions.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
public class ObjectSpaceMap extends SerializableBean
{
  private static final Logger log = LoggerFactory.getLogger(ObjectSpaceMap.class);

  static protected HashMap<String, ObjectSpaceMap> osmap = new HashMap<>();

  static public ObjectSpaceMap get(String engineName)
  {
    var osm = osmap.get(engineName);
    if (osm == null)
    {
      osm = new ObjectSpaceMap();
      osm.init(engineName);
      osmap.put(engineName, osm);
    }
    return osm;
  }

  String engineName;
  ArrayList<String> spaceNames = new ArrayList<>();
  HashMap<String, ObjectSpace> spacesByName = new HashMap<>();
  HashSet<SpaceEvent> eventSet = new HashSet<>();

  public ObjectSpaceMap() {}

  public void init(String engineName)
  {
    var props = PropUtils.getFromKey(engineName);
    spaceNames = PropUtils.getList("spaces", spaceNames, props);
    for (var aName : spaceNames)
    {
      var aSpace = new ObjectSpace();
      aSpace.init(aName, engineName);
      spacesByName.put(aName, aSpace);
      ObjectSpace.setSpaceMap(this);
    }
  }

  public ObjectSpace getSpace(String aSpaceName)
  {
    return spacesByName.get(aSpaceName);
  }

  public ArrayList<String> getSpaceNames() { return spaceNames; }

  public Collection<ObjectSpace> getSpaces() { return spacesByName.values(); }

  public void cacheAll() throws PersistException
  {
    for (var aName : spaceNames)
    {
      var aSpace = spacesByName.get(aName);
      aSpace.cacheAll();
    }
  }

  public void setListener(SpaceEventListener aListener)
  {
    for (var aName : spaceNames)
    {
      var aSpace = spacesByName.get(aName);
      aSpace.addListener(aListener);
    }
  }
}
