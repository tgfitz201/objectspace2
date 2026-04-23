package com.j2eeKit.test;

import com.j2eeKit.beans.SerializableBean;
import com.j2eeKit.sqlengine.ArrayOfMaps;
import com.j2eeKit.sqlengine.MapOfArrays;

public class ResultHolder extends SerializableBean {

  ArrayOfMaps aom = null;
  MapOfArrays moa = null;

  public ArrayOfMaps getAom() {
    return aom;
  }

  public void setAom(ArrayOfMaps aom) {
    this.aom = aom;
  }

  public MapOfArrays getMoa() {
    return moa;
  }

  public void setMoa(MapOfArrays moa) {
    this.moa = moa;
  }
}
