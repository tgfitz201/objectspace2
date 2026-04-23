package com.objectspace.trading;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TraderRepo extends JpaRepository<Trader, Integer> {
  Optional<Trader> findByKey(String key);
  void deleteByKey(String key);
}
