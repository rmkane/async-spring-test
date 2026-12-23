package org.acme.common.core.web;

/** Endpoint paths, shared so both servers expose the same API. */
public final class ApiPaths {

    public static final String BASE = "/api";
    public static final String DELAY = "/delay";
    public static final String DELAY_BLOCKING = "/delay/blocking";

    private ApiPaths() {
    }
}
