package com.objectspace.springHibernate;

import java.util.List;

/**
 * Generic DAO template interface.
 *
 * For type-safe persistence, prefer the Spring Data JPA repositories
 * (CourseDao, RestrictedPartyDao) instead.
 */
public interface DaoTemplate<T>
{
  void store(T o);

  void delete(Integer id);

  T findById(Integer id);

  List<T> findAll();
}
