package com.objectspace.trading.rest;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.objectspace.trading.Trader;
import com.objectspace.trading.TradingService;

@RestController
@RequestMapping("/api/traders")
public class TraderController {

  private final TradingService service;

  public TraderController(TradingService service) {
    this.service = service;
  }

  @GetMapping
  public List<Trader> all() { return service.listTraders(); }

  @GetMapping("/{key}")
  public ResponseEntity<Trader> byKey(@PathVariable String key) {
    return service.readTrader(key)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public Trader create(@RequestBody Trader t) { return service.createTrader(t); }

  @PutMapping("/{key}")
  public Trader update(@PathVariable String key, @RequestBody Trader t) {
    t.setName(key);
    return service.updateTrader(t);
  }

  @DeleteMapping("/{key}")
  public ResponseEntity<Void> delete(@PathVariable String key) {
    service.deleteTrader(key);
    return ResponseEntity.noContent().build();
  }
}
