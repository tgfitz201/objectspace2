package com.objectspace.trading;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.objectspace.CacheSpace;
import com.objectspace.ConcurrencyException;

/**
 * Transactional + caching facade over Trader/Book/Trade.
 *
 * Write-through: JPA commits first, then the CacheSpace is updated so cache
 * state only ever reflects committed data. Reads hit the cache first and fall
 * back to JPA with a cache warm-up on miss.
 */
@Service
public class TradingService {

  private final TraderRepo traderRepo;
  private final BookRepo bookRepo;
  private final TradeRepo tradeRepo;

  private final CacheSpace<Trader> traderSpace;
  private final CacheSpace<Book> bookSpace;
  private final CacheSpace<Trade> tradeSpace;

  public TradingService(TraderRepo traderRepo, BookRepo bookRepo, TradeRepo tradeRepo) {
    this.traderRepo = traderRepo;
    this.bookRepo = bookRepo;
    this.tradeRepo = tradeRepo;

    this.traderSpace = new CacheSpace<>(Trader.class, "Traders");
    this.bookSpace = new CacheSpace<>(Book.class, "Books");
    this.tradeSpace = new CacheSpace<>(Trade.class, "Trades");
  }

  public CacheSpace<Trader> getTraderSpace() { return traderSpace; }
  public CacheSpace<Book> getBookSpace() { return bookSpace; }
  public CacheSpace<Trade> getTradeSpace() { return tradeSpace; }

  // ---- Trader ----

  @Transactional
  public Trader createTrader(Trader t) {
    Trader saved = traderRepo.save(t);
    traderSpace.removeFromCache(saved.getKey());
    if (saved.getVersionId() == 0) saved.setVersionId(1);
    traderSpace.getCache().put(saved.getKey(), saved);
    return saved;
  }

  @Transactional(readOnly = true)
  public Optional<Trader> readTrader(String key) {
    Trader cached = traderSpace.read(key);
    if (cached != null) return Optional.of(cached);
    Optional<Trader> fromDb = traderRepo.findByKey(key);
    fromDb.ifPresent(t -> traderSpace.getCache().put(t.getKey(), t));
    return fromDb;
  }

  @Transactional(readOnly = true)
  public List<Trader> listTraders() { return traderRepo.findAll(); }

  @Transactional
  public Trader updateTrader(Trader t) {
    Trader current = traderRepo.findByKey(t.getKey())
        .orElseThrow(() -> new IllegalArgumentException("No trader " + t.getKey()));
    if (current.getVersionId() != t.getVersionId()) {
      throw new ConcurrencyException("Traders", t.getKey(),
          current.getVersionId(), t.getVersionId());
    }
    current.setDesk(t.getDesk());
    current.setRegion(t.getRegion());
    current.setHireDate(t.getHireDate());
    Trader saved = traderRepo.save(current);
    traderSpace.getCache().put(saved.getKey(), saved);
    return saved;
  }

  @Transactional
  public void deleteTrader(String key) {
    traderRepo.deleteByKey(key);
    traderSpace.removeFromCache(key);
  }

  // ---- Book ----

  @Transactional
  public Book createBook(Book b) {
    Book saved = bookRepo.save(b);
    bookSpace.removeFromCache(saved.getKey());
    if (saved.getVersionId() == 0) saved.setVersionId(1);
    bookSpace.getCache().put(saved.getKey(), saved);
    return saved;
  }

  @Transactional(readOnly = true)
  public Optional<Book> readBook(String key) {
    Book cached = bookSpace.read(key);
    if (cached != null) return Optional.of(cached);
    Optional<Book> fromDb = bookRepo.findByKey(key);
    fromDb.ifPresent(b -> bookSpace.getCache().put(b.getKey(), b));
    return fromDb;
  }

  @Transactional(readOnly = true)
  public List<Book> listBooks() { return bookRepo.findAll(); }

  @Transactional
  public Book updateBook(Book b) {
    Book current = bookRepo.findByKey(b.getKey())
        .orElseThrow(() -> new IllegalArgumentException("No book " + b.getKey()));
    if (current.getVersionId() != b.getVersionId()) {
      throw new ConcurrencyException("Books", b.getKey(),
          current.getVersionId(), b.getVersionId());
    }
    current.setCurrency(b.getCurrency());
    current.setDesk(b.getDesk());
    current.setOpenDate(b.getOpenDate());
    Book saved = bookRepo.save(current);
    bookSpace.getCache().put(saved.getKey(), saved);
    return saved;
  }

  @Transactional
  public void deleteBook(String key) {
    bookRepo.deleteByKey(key);
    bookSpace.removeFromCache(key);
  }

  // ---- Trade ----

  @Transactional
  public Trade createTrade(Trade t) {
    Trade saved = tradeRepo.save(t);
    tradeSpace.removeFromCache(saved.getKey());
    if (saved.getVersionId() == 0) saved.setVersionId(1);
    tradeSpace.getCache().put(saved.getKey(), saved);
    return saved;
  }

  @Transactional(readOnly = true)
  public Optional<Trade> readTrade(String key) {
    Trade cached = tradeSpace.read(key);
    if (cached != null) return Optional.of(cached);
    Optional<Trade> fromDb = tradeRepo.findByKey(key);
    fromDb.ifPresent(tr -> tradeSpace.getCache().put(tr.getKey(), tr));
    return fromDb;
  }

  @Transactional(readOnly = true)
  public List<Trade> listTrades() { return tradeRepo.findAll(); }

  @Transactional(readOnly = true)
  public List<Trade> tradesForTrader(String traderKey) {
    return tradeRepo.findByTrader_Key(traderKey);
  }

  @Transactional(readOnly = true)
  public List<Trade> tradesForBook(String bookKey) {
    return tradeRepo.findByBook_Key(bookKey);
  }

  @Transactional
  public void deleteTrade(String key) {
    tradeRepo.deleteByKey(key);
    tradeSpace.removeFromCache(key);
  }

  public void clearAllCaches() {
    traderSpace.clear();
    bookSpace.clear();
    tradeSpace.clear();
  }
}
