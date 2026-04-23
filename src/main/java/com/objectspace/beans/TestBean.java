package com.objectspace.beans;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TestBean extends SerializableBean {

  private static final Logger log = LoggerFactory.getLogger(TestBean.class);

  String aString;
  int anInt;
  double aDouble;
  ArrayList<String> sArray = new ArrayList<>();
  ArrayList<Double> dArray = new ArrayList<>();
  Map<String, TestBean> beanMap = new LinkedHashMap<>();
  TestBean testBean;

  public TestBean() {
    key = "TestBean";
    aString = "sValue";
    anInt = 1;
    aDouble = 1.0;
    for (int i = 0; i < 10; i++) {
      sArray.add(Integer.toString(i));
      dArray.add((double) i);
    }
  }

  public double getADouble() {
    return aDouble;
  }

  public void setADouble(double double1) {
    aDouble = double1;
  }

  public int getAnInt() {
    return anInt;
  }

  public void setAnInt(int anInt) {
    this.anInt = anInt;
  }

  public String getAString() {
    return aString;
  }

  public void setAString(String string) {
    aString = string;
  }

  public Map<String, TestBean> getBeanMap() {
    return beanMap;
  }

  public void setBeanMap(Map<String, TestBean> beanMap) {
    this.beanMap = beanMap;
  }

  public ArrayList<Double> getDArray() {
    return dArray;
  }

  public void setDArray(ArrayList<Double> array) {
    dArray = array;
  }

  public ArrayList<String> getSArray() {
    return sArray;
  }

  public void setSArray(ArrayList<String> array) {
    sArray = array;
  }

  public TestBean getTestBean() {
    return testBean;
  }

  public void setTestBean(TestBean testBean) {
    this.testBean = testBean;
  }

  public static void main(String[] args) {
    var b = new TestBean();
    b.setKeyFromHash();
    b.testBean = new TestBean();
    b.testBean.setKeyFromHash();
    b.testBean.testBean = new TestBean();

    for (int i = 0; i < 10; i++) {
      b.beanMap.put("bean-" + i, new TestBean());
    }

    log.info("Hash: {}", b.hash());

    // XML round-trip
    var xml = b.toXML();
    log.info("=== XML ===\n{}", xml);

    var fromXml = SerializableBean.fromXML(xml, TestBean.class);
    log.info("XML round-trip key: {}", fromXml.getKey());
    log.info("XML round-trip beanMap size: {}", fromXml.getBeanMap().size());
    log.info("XML round-trip nested bean key: {}", fromXml.getTestBean().getKey());

    // JSON round-trip
    var json = b.toJSON();
    log.info("=== JSON ===\n{}", json);

    var fromJson = SerializableBean.fromJSON(json, TestBean.class);
    log.info("JSON round-trip key: {}", fromJson.getKey());
    log.info("JSON round-trip beanMap size: {}", fromJson.getBeanMap().size());
    log.info("JSON round-trip nested bean key: {}", fromJson.getTestBean().getKey());
    log.info("JSON round-trip aString: {}", fromJson.getAString());
    log.info("JSON round-trip sArray: {}", fromJson.getSArray());

    // BSON round-trip
    var bson = b.toBSON();
    log.info("=== BSON Document ===\n{}", bson.toJson());

    TestBean fromBson = SerializableBean.fromBSON(bson, TestBean.class);
    log.info("BSON round-trip key: {}", fromBson.getKey());
    log.info("BSON round-trip beanMap size: {}", fromBson.getBeanMap().size());
    log.info("BSON round-trip nested bean key: {}", fromBson.getTestBean().getKey());
    log.info("BSON round-trip aString: {}", fromBson.getAString());
    log.info("BSON round-trip sArray: {}", fromBson.getSArray());

    // BSON byte[] round-trip
    var bytes = b.toBytes();
    log.info("BSON byte[] size: {} bytes", bytes.length);
    TestBean fromBytes = SerializableBean.fromBytes(bytes);
    log.info("BSON bytes round-trip key: {}", fromBytes.getKey());
    log.info("BSON bytes round-trip beanMap size: {}", fromBytes.getBeanMap().size());
  }
}
