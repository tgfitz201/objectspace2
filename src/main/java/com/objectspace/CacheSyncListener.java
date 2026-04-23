/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace;

import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.objectspace.jms.JMSEventModel;
import com.objectspace.sqlengine.TxnEvent;

/**
 * CacheSyncListener -
 *
 * Listens for TxnEvent which is fired whenever a Create,
 * Update, or Remove happens to an ObjectSpace. Synchronizes local
 * cache by removing changed objects. Listens to JMS Messages and notifies
 * itself (subscribeAsJMSModel) via the doEvent listener interface.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
public class CacheSyncListener extends JMSEventModel<TxnEvent>
{
  private static final Logger log = LoggerFactory.getLogger(CacheSyncListener.class);

  public CacheSyncListener() { super.setSubscribeJMSAsModel(true); }

  @Override
  public void init()
  {
    setSubscribeJMSAsModel(true);
    addListener(this);
    super.init();
  }

  /*******
   * doEvent: TxnEvent Listener (clears cache after update).
   *******/
  @Override
  public void doEvent(TxnEvent e)
  {
    log.info("CacheListener Received TxnEvent: {}", e.toXML());
    var events = new ArrayList<>(e.getWriteSet());
    var m = ObjectSpaceMap.get(e.getEngineName());
    for (var item : events)
    {
      if (item instanceof SpaceEvent se) {
        var os = m.getSpace(se.getSpaceName());
        os.removeFromCache(se.getKey());
      }
    }
  }

  public static void doListen()
  {
    var t = new Thread(() -> {
      var csl = new CacheSyncListener();
      csl.init();
      try
      {
        while (true) Thread.sleep(1000);
      }
      catch (InterruptedException e)
      {
        Thread.currentThread().interrupt();
        log.debug("CacheSyncListener interrupted");
      }
    });
    t.start();
  }

  public static void main(String[] args)
  {
    doListen();
  }
}
