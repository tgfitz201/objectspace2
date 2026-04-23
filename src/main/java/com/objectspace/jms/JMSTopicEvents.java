/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.jms;

/**
 * JMSTopicEvents - Generic JMS Pub/Sub engine parameterized
 * on the Object event model. Acts as publisher or subscriber
 * on {@code <EventType>} over a JMS topic.
 *
 * <p>Modernized for Spring Boot 3.4 / Jakarta JMS with ActiveMQ Artemis.
 * Sending is delegated to {@link org.springframework.jms.core.JmsTemplate};
 * receiving uses {@link jakarta.jms.MessageListener} (wired via Spring's
 * {@code DefaultMessageListenerContainer} or {@code @JmsListener}).
 *
 * @author Tim Fitzgerald
 * @version 4.0
 * @see JMSEventModel
 */

import java.io.Serializable;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.ObjectMessage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.core.JmsTemplate;

public class JMSTopicEvents<EventType> implements MessageListener {

    private static final Logger log = LoggerFactory.getLogger(JMSTopicEvents.class);

    protected String topicName = "jmsEventTopic";
    protected JmsTemplate jmsTemplate;
    protected boolean isListener = false;

    public JMSTopicEvents() {}

    public JMSTopicEvents(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public JMSTopicEvents(JmsTemplate jmsTemplate, String topicName) {
        this.jmsTemplate = jmsTemplate;
        this.topicName = topicName;
    }

    // --- accessors -----------------------------------------------------------

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public JmsTemplate getJmsTemplate() {
        return jmsTemplate;
    }

    public void setJmsTemplate(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    public boolean isListener() {
        return isListener;
    }

    public void setListener(boolean listener) {
        this.isListener = listener;
    }

    // --- MessageListener -----------------------------------------------------

    @Override
    public void onMessage(Message msg) {
        try {
            if (msg instanceof ObjectMessage objectMessage) {
                @SuppressWarnings("unchecked")
                var event = (EventType) objectMessage.getObject();
                onObjectEvent(event);
            } else {
                log.warn("Received unexpected message type: {}", msg.getClass().getName());
            }
        } catch (JMSException e) {
            log.error("Error processing inbound JMS message", e);
        }
    }

    /**
     * Override this method to handle received events.
     */
    public void onObjectEvent(EventType obj) {
        log.info("Received: {}", obj);
    }

    // --- sending -------------------------------------------------------------

    /**
     * Send an object event to the configured JMS topic via {@link JmsTemplate}.
     */
    public void sendObjectEvent(EventType anObj) {
        try {
            jmsTemplate.convertAndSend(topicName, (Serializable) anObj);
        } catch (Exception e) {
            log.error("Failed to send object event", e);
        }
    }

    /**
     * Send a pre-built {@link Message} to the configured JMS topic.
     */
    public void send(Message aMsg) {
        try {
            jmsTemplate.convertAndSend(topicName, aMsg);
        } catch (Exception e) {
            log.error("Failed to send JMS message", e);
        }
    }

    /**
     * Close is now a no-op -- connection lifecycle is managed by Spring's
     * connection factory / pool.
     */
    public void close() {
        // Spring manages the JMS connection lifecycle.
    }

    /**
     * Initialization is now handled by Spring dependency injection.
     * This method is retained for API compatibility but performs no work.
     */
    public void init() {
        // Spring Boot auto-configures the JmsTemplate and connection factory.
        log.debug("JMSTopicEvents initialized (Spring-managed)");
    }

    /**
     * Subscribe is now handled declaratively via {@code @JmsListener} or by
     * configuring a {@code DefaultMessageListenerContainer} bean in Spring.
     * This method is retained as a no-op for API compatibility.
     */
    public void subscribe(String aMessageSelector) {
        log.info("Subscribe called with selector '{}' -- use @JmsListener or " +
                "DefaultMessageListenerContainer for Spring-managed subscriptions", aMessageSelector);
    }
}
