package com.objectspace.springHibernate;

import java.util.List;

import com.objectspace.beans.SerializableBean;

/**
 * Type-switching DAO wrapper for dynamic entity-type operations via JpaDao.
 *
 * For type-safe persistence, prefer the Spring Data JPA repositories
 * (CourseDao, RestrictedPartyDao) instead.
 */
public class DaoType<T extends SerializableBean> implements Dao<T>
{
  private Class<T> type;
  private final Dao<SerializableBean> dao;

  @SuppressWarnings("unchecked")
  DaoType(Class<T> aType, Dao<? extends SerializableBean> aDao)
  {
    type = aType;
    dao = (Dao<SerializableBean>) aDao;
  }

  @Override
  public void setTemplateClass(Class aClass)
  {
    type = aClass;
  }

  @Override
  public Class<T> getTemplateClass()
  {
    return type;
  }

  @Override
  @SuppressWarnings("unchecked")
  public void merge(T o)
  {
    dao.merge(o);
  }

  @Override
  public void delete(Integer id)
  {
    dao.delete(id);
  }

  @Override
  @SuppressWarnings("unchecked")
  public T findById(Integer id)
  {
    return (T) dao.findById(id);
  }

  @Override
  @SuppressWarnings("unchecked")
  public T findByKey(String aKey)
  {
    return (T) dao.findByKey(aKey);
  }

  @Override
  @SuppressWarnings("unchecked")
  public List<T> findAll()
  {
    return (List<T>) (List<?>) dao.findAll();
  }

  @Override
  @SuppressWarnings("unchecked")
  public List<String> findAllKeys()
  {
    return dao.findAllKeys();
  }

  /** Sets the template class on the underlying DAO to this type. */
  public void type()
  {
    dao.setTemplateClass(type);
  }
}
