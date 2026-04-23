package com.objectspace.springHibernate;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import com.objectspace.beans.SerializableBean;

@Entity
@Table(name = "COURSE_JPA")
public class Course extends SerializableBean
{

  @Column(name = "TITLE", length = 100, nullable = false)
  private String title;

  @Column(name = "BEGIN_DATE")
  private Date beginDate;

  @Column(name = "END_DATE")
  private Date endDate;

  @Column(name = "FEE")
  private int fee;

  public Course()
  {
  }

  public Course(String title, Date beginDate, Date endDate, int fee)
  {
    this.title = title;
    this.beginDate = beginDate;
    this.endDate = endDate;
    this.fee = fee;
  }

  public Date getBeginDate()
  {
    return beginDate;
  }

  public Date getEndDate()
  {
    return endDate;
  }

  public int getFee()
  {
    return fee;
  }

  public Integer getId()
  {
    return getOid();
  }

  public String getTitle()
  {
    return title;
  }

  public void setBeginDate(Date beginDate)
  {
    this.beginDate = beginDate;
  }

  public void setEndDate(Date endDate)
  {
    this.endDate = endDate;
  }

  public void setFee(int fee)
  {
    this.fee = fee;
  }

  public void setId(Integer id)
  {
    setOid(id);
  }

  public void setTitle(String title)
  {
    this.title = title;
  }
}
