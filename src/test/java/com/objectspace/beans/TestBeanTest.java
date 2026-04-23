package com.objectspace.beans;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TestBeanTest {

    @Test
    void testBeanCreation() {
        var bean = new TestBean();
        assertThat(bean.getKey()).isEqualTo("TestBean");
        assertThat(bean.getAString()).isEqualTo("sValue");
        assertThat(bean.getAnInt()).isEqualTo(1);
        assertThat(bean.getADouble()).isEqualTo(1.0);
        assertThat(bean.getSArray()).hasSize(10);
        assertThat(bean.getDArray()).hasSize(10);
    }

    @Test
    void testSetKeyFromHash() {
        var bean = new TestBean();
        bean.setKeyFromHash();
        assertThat(bean.getKey()).isNotNull();
        assertThat(bean.getKey()).isNotEqualTo("TestBean");
    }

    @Test
    void testXmlSerialization() {
        var bean = new TestBean();
        String xml = bean.toXML();
        assertThat(xml).isNotEmpty();
        assertThat(xml).contains("TestBean");
    }

    @Test
    void testNestedBeans() {
        var bean = new TestBean();
        bean.setTestBean(new TestBean());
        for (int i = 0; i < 5; i++) {
            bean.getBeanMap().put("bean-" + i, new TestBean());
        }
        assertThat(bean.getTestBean()).isNotNull();
        assertThat(bean.getBeanMap()).hasSize(5);
    }

    @Test
    void testClone() {
        var bean = new TestBean();
        bean.setAString("cloneTest");
        var cloned = (TestBean) bean.clone();
        assertThat(cloned).isNotNull();
        assertThat(cloned.getAString()).isEqualTo("cloneTest");
        assertThat(cloned).isNotSameAs(bean);
    }

    @Test
    void testHash() {
        var bean1 = new TestBean();
        var bean2 = new TestBean();
        // Same default values should produce same hash
        assertThat(bean1.hash()).isEqualTo(bean2.hash());
    }
}
