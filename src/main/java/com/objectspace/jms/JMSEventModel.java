/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.jms;

import com.objectspace.model.EventModel;

/**
 * JMSEventModel - Event Model Listener that receives JMS messages and notifies
 * listeners, or listens for events and publishes them over JMS (allows for
 * cascading models as listeners).
 *
 * <p>Modernized for Spring Boot 3.4 / Jakarta JMS with ActiveMQ Artemis.
 *
 * @version 4.0
 * @author Tim Fitzgerald
 */
public class JMSEventModel<EventType> extends EventModel<EventType> {

    protected boolean publishJMSAsListener = false;
    protected boolean subscribeJMSAsModel = false;
    protected JMSObjectEvents<EventType> events = new JMSObjectEvents<>();

    public JMSEventModel() {}

    public JMSEventModel(JMSObjectEvents<EventType> events) {
        this.events = events;
    }

    public boolean isPublishJMSAsListener() {
        return publishJMSAsListener;
    }

    public void setPublishJMSAsListener(boolean publishJMSAsListener) {
        this.publishJMSAsListener = publishJMSAsListener;
    }

    public boolean isSubscribeJMSAsModel() {
        return subscribeJMSAsModel;
    }

    public void setSubscribeJMSAsModel(boolean subscribeJMSAsModel) {
        this.subscribeJMSAsModel = subscribeJMSAsModel;
    }

    public JMSObjectEvents<EventType> getEvents() {
        return events;
    }

    public void setEvents(JMSObjectEvents<EventType> events) {
        this.events = events;
    }

    public void init() {
        if (subscribeJMSAsModel) {
            events = new JMSObjectEvents<>() {
                @Override
                public void onObjectEvent(EventType e) {
                    notifyListeners(e);
                }
            };
        }
    }

    @Override
    public void doEvent(EventType anEvent) {
        if (publishJMSAsListener) {
            events.sendObjectEvent(anEvent);
        }
    }
}
