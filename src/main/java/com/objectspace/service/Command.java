/** Copyright Infoworks Inc., Tim Fitzgerald 1999 - 2007 All Rights Reserved, See License. */

package com.objectspace.service;

import java.util.concurrent.Callable;

import com.objectspace.beans.SerializableBean;

/**
 * Parameterized Command pattern: fires execute on a parameterized request
 * and returns a parameterized result.
 *
 * @param <Request>  the request type
 * @param <Response> the response type
 *
 * @author Tim Fitzgerald
 */
public abstract class Command<Request, Response> extends SerializableBean
    implements Callable<Response> {

    protected Request request;
    protected Response result;
    protected Exception exception;

    public Response execute() {
        return null;
    }

    @Override
    public Response call() {
        return execute();
    }

    public Request getRequest() {
        return request;
    }

    public void setRequest(Request request) {
        this.request = request;
    }

    public Response getResult() {
        return result;
    }

    public void setResult(Response result) {
        this.result = result;
    }

    public Exception getException() {
        return exception;
    }

    public void setException(Exception exception) {
        this.exception = exception;
    }
}
