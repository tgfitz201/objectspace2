package com.objectspace.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.objectspace.service.test.TestCommand3;

import org.junit.jupiter.api.Test;

class CommandTest {

    @Test
    void testCommandRequestResponse() {
        var command = new Command<String, Integer>() {
            @Override
            public Integer execute() {
                return Integer.parseInt(getRequest()) * 2;
            }
        };
        command.setRequest("21");
        Integer result = command.execute();
        assertThat(result).isEqualTo(42);
    }

    @Test
    void testCallDelegatesToExecute() {
        var command = new Command<String, String>() {
            @Override
            public String execute() {
                return "executed:" + getRequest();
            }
        };
        command.setRequest("test");
        assertThat(command.call()).isEqualTo("executed:test");
    }

    @Test
    void testCommandException() {
        var command = new Command<Void, Void>() {
            @Override
            public Void execute() {
                throw new RuntimeException("test error");
            }
        };
        assertThatThrownBy(command::execute)
            .isInstanceOf(RuntimeException.class)
            .hasMessage("test error");
    }

    @Test
    void testTestCommand3ThrowsException() {
        var cmd = new TestCommand3();
        assertThatThrownBy(cmd::execute)
            .isInstanceOf(RuntimeException.class)
            .hasMessage("TestException");
    }

    @Test
    void testCommandXmlSerialization() {
        var command = new Command<String, String>() {};
        command.setRequest("hello");
        command.setKey("testCmd");
        String xml = command.toXML();
        assertThat(xml).isNotEmpty();
        assertThat(xml).contains("hello");
    }
}
