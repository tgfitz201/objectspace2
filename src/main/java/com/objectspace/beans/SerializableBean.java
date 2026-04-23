/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.beans;

import java.io.Serializable;
import java.time.Instant;
import java.util.Date;

import org.bson.Document;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Version;

/**
 * Class com.beans.SerializableBean - Superclass for all serializable and XML
 * convertible beans. These include all objects which must be stored, serialized
 * as XML, compared, sent to or received from a service.
 *
 * @author Tim Fitzgerald
 */
@SuppressWarnings("serial")
@MappedSuperclass
public class SerializableBean implements Serializable, Comparable<SerializableBean> {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  @Column(name = "OID")
  protected int oid = 0;

  @Column(name = "SKEY",
      unique = true, updatable = false,
      nullable = false, length = 256)
  protected String key;

  @Version
  @Column(name = "VERSION")
  protected int version = 0;

  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "lastMod")
  protected Date lastMod = new Date();

  public SerializableBean() {
    lastMod = Date.from(Instant.now());
  }

  public String getKey() {
    return key;
  }

  public void setKey(String key) {
    this.key = key;
  }

  public Integer getOid() {
    return oid;
  }

  public void setOid(Integer oid) {
    this.oid = oid;
  }

  public int getVersionId() {
    return version;
  }

  public void setVersionId(int version) {
    this.version = version;
  }

  public Date getLastMod() {
    return lastMod;
  }

  public void setLastMod(Date lastMod) {
    this.lastMod = lastMod;
  }

  public void setKeyFromHash() {
    setKey(Integer.toString(hashCode()));
  }

  public void setKeyFromOID() {
    setKey(Long.toString(getOid()));
  }

  @Override
  public boolean equals(Object compareTo) {
    return EqualsBuilder.reflectionEquals(this, compareTo);
  }

  public int hash() {
    return HashCodeBuilder.reflectionHashCode(this);
  }

  @Override
  public int compareTo(SerializableBean obj) {
    return CompareToBuilder.reflectionCompare(this, obj);
  }

  @Override
  public String toString() {
    return toXML();
  }

  public String toXML() {
    return XMLBuilder.toXML(this);
  }

  public static SerializableBean fromXML(String xml) {
    return XMLBuilder.fromXML(xml, SerializableBean.class);
  }

  public static <T extends SerializableBean> T fromXML(String xml, Class<T> clazz) {
    return XMLBuilder.fromXML(xml, clazz);
  }

  public String toJSON() {
    return JSONBuilder.toJSON(this);
  }

  public static SerializableBean fromJSON(String json) {
    return JSONBuilder.fromJSON(json, SerializableBean.class);
  }

  public static <T extends SerializableBean> T fromJSON(String json, Class<T> clazz) {
    return JSONBuilder.fromJSON(json, clazz);
  }

  // --- BSON serialization ---

  public Document toBSON() {
    return BSONBuilder.toBSON(this);
  }

  public byte[] toBytes() {
    return BSONBuilder.toBytes(this);
  }

  public static <T> T fromBSON(Document doc) {
    return BSONBuilder.fromBSON(doc);
  }

  public static <T> T fromBSON(Document doc, Class<T> clazz) {
    return BSONBuilder.fromBSON(doc, clazz);
  }

  public static <T> T fromBytes(byte[] bytes) {
    return BSONBuilder.fromBytes(bytes);
  }

  @Override
  public SerializableBean clone() {
    return (SerializableBean) CloneStream.copy(this);
  }
}
