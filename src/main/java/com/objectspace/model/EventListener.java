/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.model;

/**
 * EventListener - Parameterized Listener for EventType events from
 * an EventModel
 *
 * @author Tim Fitzgerald
 * @version 3.1
 * @see EventModel
 */
public interface EventListener<EventType> extends java.util.EventListener {

  /**
   * doEvent: Accepts an event from an EventModel.
   */
  void doEvent(EventType anEvent);
}
