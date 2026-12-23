package org.acme.common.core.web;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Endpoint paths. Both servers expose every strategy at the same path, so a
 * client can compare them by swapping only the host.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiPaths {

    public static final String BASE = "/api/delay";

    /** Sleeps on the thread that handles the request. */
    public static final String BLOCKING = "/blocking";

    /** Sleeps on a virtual thread; the request thread is released. */
    public static final String VIRTUAL_THREADS = "/virtual-threads";

    /** Waits on a timer; no thread is held. */
    public static final String NON_BLOCKING = "/non-blocking";
}
