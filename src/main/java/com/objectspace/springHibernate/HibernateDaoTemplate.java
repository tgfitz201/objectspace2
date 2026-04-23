package com.objectspace.springHibernate;

import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;

import org.springframework.transaction.annotation.Transactional;

/**
 * Modernized DAO template -- replaces the legacy Hibernate 3 SessionFactory
 * approach with Jakarta Persistence EntityManager.
 *
 * For most use-cases, prefer the type-safe Spring Data JPA repositories
 * (CourseDao, RestrictedPartyDao) instead. This class is retained as a
 * migration bridge for code that previously depended on HibernateDaoTemplate.
 */
public class HibernateDaoTemplate<T> implements DaoTemplate<T>
{

  @PersistenceContext
  private EntityManager entityManager;

  private Class<T> templateClass;
  private String className;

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
  public void store(T obj)
  {
    entityManager.merge(obj);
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
