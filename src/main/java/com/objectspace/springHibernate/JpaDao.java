package com.objectspace.springHibernate;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.objectspace.beans.SerializableBean;

/**
 * Modernized generic JPA DAO using Jakarta Persistence and EntityManager.
 *
 * For most use-cases, prefer the type-safe Spring Data JPA repositories
 * (CourseDao, RestrictedPartyDao) instead. This class is retained for
 * scenarios that need dynamic entity-type switching at runtime.
 */
@Repository("JpaDao")
public class JpaDao implements Dao<SerializableBean>
{

  @PersistenceContext
  private EntityManager entityManager;

  private Class<? extends SerializableBean> templateClass;

  public JpaDao()
  {
  }

  @Override
  public Class<? extends SerializableBean> getTemplateClass()
  {
    return templateClass;
  }

  @Override
  public void setTemplateClass(Class aClass)
  {
    templateClass = aClass;
  }

  private String getClassName()
  {
    return templateClass.getSimpleName();
  }

  @Override
  @Transactional
  public void merge(SerializableBean o)
  {
    entityManager.merge(o);
  }

  @Override
  @Transactional
  public void delete(Integer id)
  {
    var entity = entityManager.find(templateClass, id);
    if (entity != null)
    {
      entityManager.remove(entity);
    }
  }

  @Override
  @Transactional(readOnly = true)
  public SerializableBean findById(Integer id)
  {
    return entityManager.find(templateClass, id);
  }

  @Override
  @Transactional(readOnly = true)
  public List<SerializableBean> findAll()
  {
    TypedQuery<SerializableBean> query =
        entityManager.createQuery("FROM " + getClassName(), SerializableBean.class);
    return query.getResultList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<String> findAllKeys()
  {
    TypedQuery<String> query =
        entityManager.createQuery("SELECT e.key FROM " + getClassName() + " e", String.class);
    return query.getResultList();
  }

  @Override
  @Transactional(readOnly = true)
  public SerializableBean findByKey(String key)
  {
    TypedQuery<SerializableBean> query =
        entityManager.createQuery("FROM " + getClassName() + " WHERE key = :key", SerializableBean.class);
    query.setParameter("key", key);
    return query.getSingleResult();
  }
}
