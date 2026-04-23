/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

import com.j2eeKit.model.EventModel;

/**
 * SpaceEventModel - Parameterized EventModel that fires an ObjectSpace event
 * whenever a Create, Update, or Delete happens to an ObjectSpace.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 */
public class SpaceEventModel extends EventModel<SpaceEvent>
{
  public SpaceEventModel()
  {
  }

  /*****************************************************************************
   * Methods For: Managing Listeners
   ****************************************************************************/

  /** Add a SpaceEventListener */
  public synchronized void addListener(SpaceEventListener l)
  {
    super.addListener(l);
  }

  /** Remove a SpaceEventListener */
  public synchronized void removeListener(SpaceEventListener l)
  {
    super.removeListener(l);
  }

  @Override
  public synchronized void resetListeners()
  {
    super.resetListeners();
  }

  /**
   * Notify all listeners that have registered interest for notification on an
   * Event.
   */
  @Override
  protected void notifyListeners(SpaceEvent anEvent)
  {
    super.notifyListeners(anEvent);
  }
}
