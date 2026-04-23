package com.objectspace.trading;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepo extends JpaRepository<Trade, Integer> {
  Optional<Trade> findByKey(String key);
  List<Trade> findByTrader_Key(String traderKey);
  List<Trade> findByBook_Key(String bookKey);
  void deleteByKey(String key);
}
