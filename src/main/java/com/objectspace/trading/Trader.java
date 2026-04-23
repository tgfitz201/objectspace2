package com.objectspace.trading;

import java.time.LocalDate;

import com.objectspace.beans.SerializableBean;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "TRADER")
public class Trader extends SerializableBean {

  @Column(name = "NAME", length = 100, nullable = false)
  private String name;

  @Column(name = "DESK", length = 60)
  private String desk;

  @Column(name = "REGION", length = 40)
  private String region;

  @Column(name = "HIRE_DATE")
  private LocalDate hireDate;

  public Trader() {}

  public Trader(String name, String desk, String region, LocalDate hireDate) {
    this.name = name;
    this.desk = desk;
    this.region = region;
    this.hireDate = hireDate;
    setKey(name);
  }

  public String getName() { return name; }
  public void setName(String name) { this.name = name; setKey(name); }

  public String getDesk() { return desk; }
  public void setDesk(String desk) { this.desk = desk; }

  public String getRegion() { return region; }
  public void setRegion(String region) { this.region = region; }

  public LocalDate getHireDate() { return hireDate; }
  public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
}
