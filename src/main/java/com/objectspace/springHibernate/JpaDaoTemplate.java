package com.objectspace.springHibernate;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import org.springframework.transaction.annotation.Transactional;

/**
 * Modernized generic JPA DAO template using Jakarta Persistence.
 *
 * For most use-cases, prefer the type-safe Spring Data JPA repositories
 * (CourseDao, RestrictedPartyDao) instead. This class is retained as a
 * reusable base for custom DAO implementations that need EntityManager
 * directly.
 */
public class JpaDaoTemplate<T> implements DaoTemplate<T>
{

  @PersistenceContext
  private EntityManager entityManager;

  private Class<T> templateClass;
  private String className;

  public JpaDaoTemplate()
  {
  }

  public String getClassName()
  {
    return className;
  }

  public void setClassName(String className)
  {
    this.className = className;
  }

  public Class<T> getTemplateClass()
  {
    return templateClass;
  }

  public void setTemplateClass(Class<T> aClass)
  {
    this.templateClass = aClass;
  }

  @Override
  @Transactional
  public void store(T o)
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
  public T findById(Integer id)
  {
    return entityManager.find(templateClass, id);
  }

  @Override
  @Transactional(readOnly = true)
  public List<T> findAll()
  {
    TypedQuery<T> query =
        entityManager.createQuery("FROM " + getClassName(), templateClass);
    return query.getResultList();
  }
}
