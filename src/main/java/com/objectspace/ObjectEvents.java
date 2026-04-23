/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

/**
 * ObjectEvents - Maps pub/sub and cache sync events for the ObjectSpace
 * library.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 **/
package com.objectspace;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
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

import com.objectspace.util.GenException;
import com.objectspace.util.ObjectUtils;
import com.objectspace.util.PropUtils;

public class ObjectEvents implements MessageListener
{
  private static final Logger log = LoggerFactory.getLogger(ObjectEvents.class);

  protected JmsTemplate jmsTemplate;
  protected DefaultMessageListenerContainer listenerContainer;
  protected Topic topic;
  protected Map<String, DefaultMessageListenerContainer> subsByQuery = new HashMap<>();
  protected boolean changeEvents = true;
  protected boolean debug = true;

  public void setReceiveChangeEvents(boolean aVal)
  {
    changeEvents = aVal;
  }

  public boolean getReceiveChangeEvents()
  {
    return changeEvents;
  }

  public void onMessage(Message msg)
  {
    if (debug)
      log.debug("onMessage: {}", msg);
    if (this.getReceiveChangeEvents())
    {
      try
      {
        var key = msg.getStringProperty("key");
        var space = msg.getStringProperty("space");
        var anObj = ((ObjectMessage) msg).getObject();
        onChangeEvent(space, key, anObj);
      }
      catch (Exception e)
      {
        log.error("ObjectEvents.onMessage", e);
      }
    }
  }

  public void onChangeEvent(String space, String key, Object anObj)
  {
    if (debug)
      log.debug("onChangeEvent: ({}, {})", space, key);
  }

  /**
   * Send a message to a JMS Topic.
   */
  public void send(Object anObj)
  {
    try
    {
      jmsTemplate.send(topic.getTopicName(), session -> {
        var msg = session.createObjectMessage();
        msg.setObject((Serializable) anObj);
        return msg;
      });
    }
    catch (Exception e)
    {
      log.error("ObjectEvents.send", e);
    }
  }

  /**
   * Send a change event message to a JMS Topic.
   */
  public void sendChangeEvent(String spaceName, String key, Object anObj)
  {
    if (debug)
      log.debug("sendChangeEvent: ({}, {})", spaceName, key);
    try
    {
      var aSpace = ObjectSpace.get(spaceName);
      final Object objToSend = (anObj == null) ? aSpace.read(key) : anObj;

      jmsTemplate.send(topic.getTopicName(), session -> {
        var msg = session.createObjectMessage();
        msg.setStringProperty("key", key);
        msg.setStringProperty("space", spaceName);
        if (objToSend != null)
        {
          try { addMsgProps(objToSend, msg); } catch (Exception ex) { throw new RuntimeException(ex); }
          msg.setObject((Serializable) objToSend);
        }
        return msg;
      });
    }
    catch (Exception e)
    {
      log.error("ObjectEvents.sendWithProperties", e);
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
   */
  public void init(JmsTemplate jmsTemplate, jakarta.jms.ConnectionFactory connectionFactory,
                   String topicName)
  {
    this.jmsTemplate = jmsTemplate;

    listenerContainer = new DefaultMessageListenerContainer();
    listenerContainer.setConnectionFactory(connectionFactory);
    listenerContainer.setDestinationName(topicName);
    listenerContainer.setPubSubDomain(true);
    listenerContainer.setMessageListener(this);
    listenerContainer.setSessionAcknowledgeMode(Session.AUTO_ACKNOWLEDGE);
    listenerContainer.afterPropertiesSet();
    listenerContainer.start();
  }

  /**
   * @deprecated Use {@link #init(JmsTemplate, jakarta.jms.ConnectionFactory, String)} instead.
   */
  @Deprecated(forRemoval = true)
  public void init(String key, Properties aProps)
  {
    throw new UnsupportedOperationException(
        "Legacy JNDI-based init is no longer supported. Use init(JmsTemplate, ConnectionFactory, topicName) instead.");
  }

  /**
   * @deprecated Use {@link #init(JmsTemplate, jakarta.jms.ConnectionFactory, String)} instead.
   */
  @Deprecated(forRemoval = true)
  public void init()
  {
    throw new UnsupportedOperationException(
        "Legacy JNDI-based init is no longer supported. Use init(JmsTemplate, ConnectionFactory, topicName) instead.");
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
        log.error("ObjectEvents.unsubscribe:", e);
        throw new GenException("ObjectEvents.unsubscribe:", e);
      }
    }
  }

  public static void addMsgProps(Object anObj, Message aMsg) throws Exception
  {
    if (anObj == null)
      return;
    var classToMap = anObj.getClass();
    Collection<Class<?>> classes = ObjectUtils.getClasses(classToMap);
    for (var currentType : classes)
    {
      var subFields = currentType.getDeclaredFields();
      for (var element : subFields)
      {
        if (Modifier.isStatic(element.getModifiers()))
          continue;
        if (!element.canAccess(anObj))
          element.setAccessible(true);
        if (element.getType().isPrimitive()
            || element.getType() == String.class
            || "key".equals(element.getName()))
        {
          var slotName = element.getName().toUpperCase();
          if (element.getType() == String.class)
            aMsg.setStringProperty(slotName, (String) element.get(anObj));
          else if (element.getType() == int.class)
            aMsg.setIntProperty(slotName, element.getInt(anObj));
          else if (element.getType() == long.class)
            aMsg.setLongProperty(slotName, element.getLong(anObj));
          else if (element.getType() == float.class)
            aMsg.setFloatProperty(slotName, element.getFloat(anObj));
          else if (element.getType() == double.class)
            aMsg.setDoubleProperty(slotName, element.getDouble(anObj));
          else if (element.getType() == boolean.class)
            aMsg.setBooleanProperty(slotName, element.getBoolean(anObj));
        }
      }
    }
  }
}
