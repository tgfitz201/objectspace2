package com.objectspace.springHibernate;

import java.util.List;

import com.objectspace.beans.SerializableBean;

/**
 * Generic DAO interface for dynamic entity-type operations.
 *
 * For type-safe persistence, prefer the Spring Data JPA repositories
 * (CourseDao, RestrictedPartyDao) instead.
 */
public interface Dao<T extends SerializableBean>
{
  void setTemplateClass(Class aClass);

  Class getTemplateClass();

  void merge(T o);

  void delete(Integer id);

  T findById(Integer id);

  T findByKey(String aKey);

  List<T> findAll();

  List<String> findAllKeys();
}
