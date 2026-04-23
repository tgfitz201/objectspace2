package com.objectspace.test;

import com.objectspace.beans.SerializableBean;
import com.objectspace.sqlengine.ArrayOfMaps;
import com.objectspace.sqlengine.MapOfArrays;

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
