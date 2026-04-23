package com.objectspace.trading;

import java.time.LocalDate;

import com.objectspace.beans.SerializableBean;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "TRADING_BOOK")
public class Book extends SerializableBean {

  @Column(name = "NAME", length = 100, nullable = false)
  private String name;

  @Column(name = "CURRENCY", length = 3)
  private String currency;

  @Column(name = "DESK", length = 60)
  private String desk;

  @Column(name = "OPEN_DATE")
  private LocalDate openDate;

  public Book() {}

  public Book(String name, String currency, String desk, LocalDate openDate) {
    this.name = name;
    this.currency = currency;
    this.desk = desk;
    this.openDate = openDate;
    setKey(name);
  }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; setKey(name); }

  public String getCurrency() { return currency; }
  public void setCurrency(String currency) { this.currency = currency; }

  public String getDesk() { return desk; }
  public void setDesk(String desk) { this.desk = desk; }

  public LocalDate getOpenDate() { return openDate; }
  public void setOpenDate(LocalDate openDate) { this.openDate = openDate; }
}
