/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.j2eeKit.objectspace;

import com.j2eeKit.beans.SerializableBean;

/**
 * SpaceEvent - This event is fired whenever a Create, Update, or Remove happens
 * to an ObjectSpace.
 *
 * @author Tim Fitzgerald
 * @version 4.0
 * @see SerializableBean
 */
public class SpaceEvent extends SerializableBean
{
  public static final String CreateAction = "Create";
  public static final String UpdateAction = "Update";
  public static final String RemoveAction = "Remove";

  protected String key;
  protected String spaceName;
  protected String engineName;
  protected String action;
  protected SerializableBean eventObject;

  public SpaceEvent() {}

  public SpaceEvent(String aSpaceName, String anAction,
      SerializableBean anObject)
  {
    key = anObject.getKey();
    spaceName = aSpaceName;
    action = anAction;
    eventObject = anObject;
  }

  /** Order by SpaceName first in sort **/
  public int compareTo(SpaceEvent se)
  {
    int c = spaceName.compareTo(se.getSpaceName());
    if (c == 0) c = super.compareTo(se);
    return c;
  }

  @Override
  public String getKey()
  {
    return key;
  }

  public String getSpaceName()
  {
    return spaceName;
  }

  public String getEngineName()
  {
    return engineName;
  }

  public String getAction()
  {
    return action;
  }

  public SerializableBean getEventObject()
  {
    return eventObject;
  }

  public void setAction(String action)
  {
    this.action = action;
  }

  public void setEngineName(String engineName)
  {
    this.engineName = engineName;
  }

  @Override
  public void setKey(String key)
  {
    this.key = key;
  }

  public void setSpaceName(String spaceName)
  {
    this.spaceName = spaceName;
  }
}
