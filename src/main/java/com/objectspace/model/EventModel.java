/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.model;

import java.util.ArrayList;
import java.util.List;

import com.objectspace.beans.SerializableBean;

/**
 * EventModel - Parameterized Bean Event Model
 *
 * @author Tim Fitzgerald
 * @version 3.1
 * @see SerializableBean
 */
public class EventModel<EventType>
    extends SerializableBean
    implements EventListener<EventType> {

  /** Table of listeners */
  protected List<EventListener<EventType>> modelListeners;

  public EventModel() {
    modelListeners = new ArrayList<>();
  }

  /**
   * Methods For: Chaining, Listeners
   */
  @Override
  public void doEvent(EventType e) {
  }

  /**
   * Add an EventListener
   */
  public synchronized void addListener(EventListener<EventType> l) {
    if (!modelListeners.contains(l)) {
      modelListeners.add(l);
    }
  }

  /**
   * Remove an EventListener
   */
  public synchronized void removeListener(EventListener<EventType> l) {
    modelListeners.remove(l);
  }

  public synchronized void resetListeners() {
    modelListeners = new ArrayList<>();
  }

  /**
   * Notify all listeners that have registered interest for
   * notification on an Event.
   */
  @SuppressWarnings("unchecked")
  protected void notifyListeners(EventType anEvent) {
    List<EventListener<EventType>> listeners;
    synchronized (this) {
      if (modelListeners.isEmpty()) return;
      listeners = new ArrayList<>(modelListeners);
    }

    for (var l : listeners) {
      l.doEvent(anEvent);
    }
  }
}
