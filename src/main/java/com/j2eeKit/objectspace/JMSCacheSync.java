/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * JMSCacheSync - Handles Cache Synchronization for the ObjectSpace Layer.
 *
 * @version 4.0
 * @author Tim Fitzgerald
 **/
public class JMSCacheSync extends JMSObjectEvents<HashSet<SpaceEvent>>
{
  private static final Logger log = LoggerFactory.getLogger(JMSCacheSync.class);

  protected ObjectSpaceMap osm;

  @Override
  public void onObjectEvent(HashSet<SpaceEvent> s)
  {
    var evl = new ArrayList<>(s);
    Collections.sort(evl);
    removeFromCache(evl);
  }

  @Override
  public void sendObjectEvent(HashSet<SpaceEvent> writeSet)
  {
    super.sendObjectEvent(writeSet);
  }

  public void removeFromCache(ArrayList<SpaceEvent> eList)
  {
    for (var e : eList)
    {
      var aSpace = osm.getSpace(e.getSpaceName());
      aSpace.removeFromCache(e.getKey());
    }
  }
}
