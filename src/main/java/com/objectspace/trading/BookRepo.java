package com.objectspace.trading;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepo extends JpaRepository<Book, Integer> {
  Optional<Book> findByKey(String key);
  void deleteByKey(String key);
}
