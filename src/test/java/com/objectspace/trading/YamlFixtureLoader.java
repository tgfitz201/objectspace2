package com.objectspace.trading;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Loads Trader / Book / Trade fixtures from YAML on the test classpath.
 * Trade YAML refers to traders and books by their name key; this loader
 * resolves those references against the loaded Trader / Book lists.
 */
public class YamlFixtureLoader {

  private static final ObjectMapper MAPPER =
      new ObjectMapper(new YAMLFactory()).registerModule(new JavaTimeModule());

  public List<Trader> loadTraders(String resource) {
    return readList(resource, Trader.class);
  }

  public List<Book> loadBooks(String resource) {
    return readList(resource, Book.class);
  }

  public List<Trade> loadTrades(String resource, List<Trader> traders, List<Book> books) {
    Map<String, Trader> traderByName = new HashMap<>();
    for (Trader t : traders) traderByName.put(t.getName(), t);
    Map<String, Book> bookByName = new HashMap<>();
    for (Book b : books) bookByName.put(b.getName(), b);

    List<TradeYaml> raws = readList(resource, TradeYaml.class);
    List<Trade> trades = new ArrayList<>(raws.size());
    for (TradeYaml r : raws) {
      Trader t = traderByName.get(r.trader);
      Book b = bookByName.get(r.book);
      if (t == null) throw new IllegalStateException("Unknown trader in " + resource + ": " + r.trader);
      if (b == null) throw new IllegalStateException("Unknown book in " + resource + ": " + r.book);
      trades.add(new Trade(r.tradeId, t, b, r.instrument, r.quantity, r.price,
          Trade.Side.valueOf(r.side), r.tradeDate));
    }
    return trades;
  }

  private <T> List<T> readList(String resource, Class<T> elementType) {
    try (InputStream in = getClass().getClassLoader().getResourceAsStream(resource)) {
      if (in == null) throw new IllegalStateException("Missing resource: " + resource);
      CollectionType type = MAPPER.getTypeFactory().constructCollectionType(List.class, elementType);
      return MAPPER.readValue(in, type);
    } catch (IOException e) {
      throw new RuntimeException("Failed to read " + resource, e);
    }
  }

  public static class TradeYaml {
    public String tradeId;
    public String trader;
    public String book;
    public String instrument;
    public int quantity;
    public BigDecimal price;
    public String side;
    public LocalDate tradeDate;
  }
}
