package com.j2eeKit.service.test;

import com.j2eeKit.service.Command;

/**
 * TestCommand3 - Forces an exception to verify that the CommandService
 * handles it gracefully, logs it, and returns the exception without
 * propagating an uncontrolled failure.
 *
 * @author Tim Fitzgerald
 */
public class TestCommand3 extends Command<Void, Void> {

    @Override
    public Void execute() {
        throw new RuntimeException("TestException");
    }
}
