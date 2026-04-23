package com.objectspace.mongo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data MongoDB repository for DocumentBean.
 *
 * @author Tim Fitzgerald
 */
@Repository
public interface DocumentBeanRepository extends MongoRepository<DocumentBean, String> {

  Optional<DocumentBean> findByKey(String key);

  List<DocumentBean> findByType(String type);

  void deleteByKey(String key);

  boolean existsByKey(String key);
}
