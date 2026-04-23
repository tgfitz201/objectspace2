package com.objectspace.trading.rest;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.objectspace.trading.Trade;
import com.objectspace.trading.TradingService;

@RestController
@RequestMapping("/api/trades")
public class TradeController {

  private final TradingService service;

  public TradeController(TradingService service) {
    this.service = service;
  }

  @GetMapping
  public List<Trade> all(@RequestParam(required = false) String traderKey,
                          @RequestParam(required = false) String bookKey) {
    if (traderKey != null) return service.tradesForTrader(traderKey);
    if (bookKey != null) return service.tradesForBook(bookKey);
    return service.listTrades();
  }

  @GetMapping("/{key}")
  public ResponseEntity<Trade> byKey(@PathVariable String key) {
    return service.readTrade(key)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public Trade create(@RequestBody Trade t) { return service.createTrade(t); }

  @DeleteMapping("/{key}")
  public ResponseEntity<Void> delete(@PathVariable String key) {
    service.deleteTrade(key);
    return ResponseEntity.noContent().build();
  }
}
