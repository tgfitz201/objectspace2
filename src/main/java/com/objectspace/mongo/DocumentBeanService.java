package com.objectspace.mongo;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

import com.objectspace.beans.BSONBuilder;
import com.objectspace.beans.SerializableBean;

/**
 * DocumentBeanService - High-level API for storing and retrieving
 * SerializableBeans in MongoDB via the header/body DocumentBean abstraction.
 *
 * @author Tim Fitzgerald
 */
@Service
@ConditionalOnBean(DocumentBeanRepository.class)
public class DocumentBeanService {

  private static final Logger log = LoggerFactory.getLogger(DocumentBeanService.class);

  private final DocumentBeanRepository repository;

  public DocumentBeanService(DocumentBeanRepository repository) {
    this.repository = repository;
  }

  /**
   * Store a SerializableBean. Creates or updates based on key.
   */
  public DocumentBean store(SerializableBean bean) {
    Document body = BSONBuilder.toBSON(bean);
    if (body == null) {
      throw new IllegalArgumentException("Failed to serialize bean to BSON");
    }

    Optional<DocumentBean> existing = repository.findByKey(bean.getKey());
    DocumentBean doc;

    if (existing.isPresent()) {
      doc = existing.get();
      doc.setBody(body);
      doc.setVersion(bean.getVersionId());
      doc.setType(bean.getClass().getName());
      doc.setUpdatedAt(new Date());
    } else {
      doc = new DocumentBean(
          bean.getKey(),
          bean.getClass().getName(),
          bean.getVersionId(),
          body
      );
    }

    return repository.save(doc);
  }

  /**
   * Retrieve a bean by its business key.
   */
  @SuppressWarnings("unchecked")
  public <T extends SerializableBean> Optional<T> findByKey(String key) {
    return repository.findByKey(key)
        .map(doc -> (T) BSONBuilder.fromBSON(doc.getBody()));
  }

  /**
   * Retrieve a bean by key with explicit type.
   */
  public <T extends SerializableBean> Optional<T> findByKey(String key, Class<T> clazz) {
    return repository.findByKey(key)
        .map(doc -> BSONBuilder.fromBSON(doc.getBody(), clazz));
  }

  /**
   * Retrieve all beans of a given type.
   */
  @SuppressWarnings("unchecked")
  public <T extends SerializableBean> List<T> findByType(Class<T> clazz) {
    return repository.findByType(clazz.getName()).stream()
        .map(doc -> (T) BSONBuilder.fromBSON(doc.getBody(), clazz))
        .collect(Collectors.toList());
  }

  /**
   * Delete a bean by its business key.
   */
  public void deleteByKey(String key) {
    repository.deleteByKey(key);
  }

  /**
   * Check if a bean exists by key.
   */
  public boolean exists(String key) {
    return repository.existsByKey(key);
  }

  /**
   * Retrieve the raw DocumentBean (header + body) by key.
   */
  public Optional<DocumentBean> findDocumentByKey(String key) {
    return repository.findByKey(key);
  }

  /**
   * Count all stored documents.
   */
  public long count() {
    return repository.count();
  }
}
