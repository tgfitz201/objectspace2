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

import com.objectspace.trading.Book;
import com.objectspace.trading.TradingService;

@RestController
@RequestMapping("/api/books")
public class BookController {

  private final TradingService service;

  public BookController(TradingService service) {
    this.service = service;
  }

  @GetMapping
  public List<Book> all() { return service.listBooks(); }

  @GetMapping("/{key}")
  public ResponseEntity<Book> byKey(@PathVariable String key) {
    return service.readBook(key)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public Book create(@RequestBody Book b) { return service.createBook(b); }

  @PutMapping("/{key}")
  public Book update(@PathVariable String key, @RequestBody Book b) {
    b.setName(key);
    return service.updateBook(b);
  }

  @DeleteMapping("/{key}")
  public ResponseEntity<Void> delete(@PathVariable String key) {
    service.deleteBook(key);
    return ResponseEntity.noContent().build();
  }
}
