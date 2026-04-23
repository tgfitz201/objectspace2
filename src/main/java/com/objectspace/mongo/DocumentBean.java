package com.objectspace.mongo;

import java.util.Date;

import org.bson.Document;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Field;

/**
 * DocumentBean - Header/body abstraction for MongoDB storage.
 *
 * Header fields (indexed, queryable):
 *   - id:        MongoDB _id (auto-generated or from bean key)
 *   - type:      Fully-qualified class name of the serialized bean
 *   - key:       Business key from SerializableBean.key
 *   - version:   Optimistic lock version
 *   - createdAt: First-persist timestamp
 *   - updatedAt: Last-modify timestamp
 *
 * Body field:
 *   - body:      The full bean serialized as an embedded BSON Document
 *
 * @author Tim Fitzgerald
 */
@org.springframework.data.mongodb.core.mapping.Document(collection = "objects")
public class DocumentBean {

  @Id
  private String id;

  @Indexed
  @Field("type")
  private String type;

  @Indexed(unique = true)
  @Field("key")
  private String key;

  @Field("version")
  private int version;

  @Field("createdAt")
  private Date createdAt;

  @Field("updatedAt")
  private Date updatedAt;

  @Field("body")
  private Document body;

  public DocumentBean() {}

  public DocumentBean(String key, String type, int version, Document body) {
    this.key = key;
    this.type = type;
    this.version = version;
    this.body = body;
    this.createdAt = new Date();
    this.updatedAt = this.createdAt;
  }

  // --- Getters/Setters ---

  public String getId() { return id; }
  public void setId(String id) { this.id = id; }

  public String getType() { return type; }
  public void setType(String type) { this.type = type; }

  public String getKey() { return key; }
  public void setKey(String key) { this.key = key; }

  public int getVersion() { return version; }
  public void setVersion(int version) { this.version = version; }

  public Date getCreatedAt() { return createdAt; }
  public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

  public Date getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

  public Document getBody() { return body; }
  public void setBody(Document body) { this.body = body; }
}
