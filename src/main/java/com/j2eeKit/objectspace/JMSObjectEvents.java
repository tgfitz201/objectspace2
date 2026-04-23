/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

/**
 * ObjectEvents - Maps pub/sub and cache sync events for the ObjectSpace
 * library.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
package com.j2eeKit.objectspace;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.MessageListener;
import jakarta.jms.ObjectMessage;
import jakarta.jms.Session;
import jakarta.jms.Topic;

import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.listener.DefaultMessageListenerContainer;

import com.j2eeKit.util.GenException;
import com.j2eeKit.util.PropUtils;

public class JMSObjectEvents<EventObjectType> implements MessageListener
{
  private static final Logger log = LoggerFactory.getLogger(JMSObjectEvents.class);

  protected JmsTemplate jmsTemplate;
  protected DefaultMessageListenerContainer listenerContainer;
  protected Topic topic;
  protected Map<String, DefaultMessageListenerContainer> subsByQuery = new HashMap<>();

  public static final String TOPIC = "jmsEventTopic";

  @SuppressWarnings("unchecked")
  public void onMessage(Message msg)
  {
    try
    {
      onObjectEvent((EventObjectType) ((ObjectMessage) msg).getObject());
    }
    catch (Exception e)
    {
      log.error("JMSObjectEvents.onMessage", e);
    }
  }

  public void onObjectEvent(EventObjectType obj)
  {
    log.info("Received: {}", obj);
  }

  /**
   * Send a message to a JMS Topic.
   */
  public void sendObjectEvent(EventObjectType anObj)
  {
    try
    {
      jmsTemplate.convertAndSend(TOPIC, (Serializable) anObj);
    }
    catch (Exception e)
    {
      log.error("JMSObjectEvents.send", e);
    }
  }

  /**
   * Send a message to a JMS Topic.
   */
  public void send(Message aMsg)
  {
    try
    {
      jmsTemplate.convertAndSend(TOPIC, aMsg);
    }
    catch (Exception e)
    {
      log.error("JMSObjectEvents.send", e);
    }
  }

  /**
   * Close JMS objects.
   */
  public void close()
  {
    if (listenerContainer != null)
    {
      listenerContainer.stop();
      listenerContainer.shutdown();
    }
  }

  /**
   * Initialize using Spring JMS infrastructure.
   * The JmsTemplate and ConnectionFactory should be injected via Spring configuration.
   */
  public void init(JmsTemplate jmsTemplate, jakarta.jms.ConnectionFactory connectionFactory)
  {
    this.jmsTemplate = jmsTemplate;

    listenerContainer = new DefaultMessageListenerContainer();
    listenerContainer.setConnectionFactory(connectionFactory);
    listenerContainer.setDestinationName(TOPIC);
    listenerContainer.setPubSubDomain(true); // Topic mode
    listenerContainer.setMessageListener(this);
    listenerContainer.setSessionAcknowledgeMode(Session.AUTO_ACKNOWLEDGE);
    listenerContainer.afterPropertiesSet();
    listenerContainer.start();
  }

  /**
   * @deprecated Use {@link #init(JmsTemplate, jakarta.jms.ConnectionFactory)} instead.
   */
  @Deprecated(forRemoval = true)
  public void init(String key, Properties aProps)
  {
    throw new UnsupportedOperationException(
        "Legacy JNDI-based init is no longer supported. Use init(JmsTemplate, ConnectionFactory) instead.");
  }

  /**
   * @deprecated Use {@link #init(JmsTemplate, jakarta.jms.ConnectionFactory)} instead.
   */
  @Deprecated(forRemoval = true)
  public void init()
  {
    throw new UnsupportedOperationException(
        "Legacy JNDI-based init is no longer supported. Use init(JmsTemplate, ConnectionFactory) instead.");
  }

  public void subscribe(String aMessageQuery)
  {
    log.debug("subscribe called with query: {}", aMessageQuery);
    // In Spring JMS, message selection is typically handled via
    // listener container configuration or @JmsListener selectors.
  }

  public void unsubscribe(String aMessageQuery)
  {
    var container = subsByQuery.remove(aMessageQuery);
    if (container != null)
    {
      try
      {
        container.stop();
        container.shutdown();
      }
      catch (Exception e)
      {
        log.error("JMSObjectEvents.unsubscribe:", e);
        throw new GenException("JMSObjectEvents.unsubscribe:", e);
      }
    }
  }
}
