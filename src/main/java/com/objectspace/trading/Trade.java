package com.objectspace.trading;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.objectspace.beans.SerializableBean;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "TRADE")
public class Trade extends SerializableBean {

  public enum Side { BUY, SELL }

  @Column(name = "TRADE_ID", length = 60, nullable = false)
  private String tradeId;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "TRADER_OID", nullable = false)
  private Trader trader;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "BOOK_OID", nullable = false)
  private Book book;

  @Column(name = "INSTRUMENT", length = 60, nullable = false)
  private String instrument;

  @Column(name = "QUANTITY", nullable = false)
  private int quantity;

  @Column(name = "PRICE", precision = 19, scale = 4, nullable = false)
  private BigDecimal price;

  @Column(name = "SIDE", length = 4, nullable = false)
  private String side;

  @Column(name = "TRADE_DATE", nullable = false)
  private LocalDate tradeDate;

  public Trade() {}

  public Trade(String tradeId, Trader trader, Book book, String instrument,
               int quantity, BigDecimal price, Side side, LocalDate tradeDate) {
    this.tradeId = tradeId;
    this.trader = trader;
    this.book = book;
    this.instrument = instrument;
    this.quantity = quantity;
    this.price = price;
    this.side = side.name();
    this.tradeDate = tradeDate;
    setKey(tradeId);
  }

  public String getTradeId() { return tradeId; }
  public void setTradeId(String tradeId) { this.tradeId = tradeId; setKey(tradeId); }

  public Trader getTrader() { return trader; }
  public void setTrader(Trader trader) { this.trader = trader; }

  public Book getBook() { return book; }
  public void setBook(Book book) { this.book = book; }

  public String getInstrument() { return instrument; }
  public void setInstrument(String instrument) { this.instrument = instrument; }

  public int getQuantity() { return quantity; }
  public void setQuantity(int quantity) { this.quantity = quantity; }

  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }

  public Side getSide() { return side == null ? null : Side.valueOf(side); }
  public void setSide(Side side) { this.side = side == null ? null : side.name(); }

  public LocalDate getTradeDate() { return tradeDate; }
  public void setTradeDate(LocalDate tradeDate) { this.tradeDate = tradeDate; }

  public BigDecimal getNotional() {
    return price == null ? BigDecimal.ZERO : price.multiply(BigDecimal.valueOf(quantity));
  }
}
