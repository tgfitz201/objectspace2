/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

import com.j2eeKit.model.EventListener;

/**
 * SpaceEventListener - Listens for events which are fired whenever a Create,
 * Update, or Remove happens to an ObjectSpace.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
public class SpaceEventListener
    implements EventListener<SpaceEvent>
{
  /*******
   * SpaceEventListener: Accepts events from a SpaceEventModel.
   *******/
  public void doEvent(SpaceEvent anEvent) throws PersistException {}
}
