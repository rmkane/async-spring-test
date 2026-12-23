package org.acme.common.core.service;

import java.time.Duration;
import java.time.Instant;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;

/**
 * Records when a delay request started; {@link #finish()} builds the response.
 * Lets callers wait however they like (blocking sleep, reactive timer, ...)
 * while the timing and response shape stay in one place.
 */
public final class DelayTimer {

    private final DelayRequest request;
    private final Instant timeIn = Instant.now();
    private final long startNanos = System.nanoTime();

    DelayTimer(DelayRequest request) {
        this.request = request;
    }

    public Duration delay() {
        return Duration.ofMillis(request.timeoutMs());
    }

    /** Builds the response; {@code thread} is whichever thread finishes the request. */
    public DelayResponse finish() {
        long elapsedMs = Duration.ofNanos(System.nanoTime() - startNanos).toMillis();
        return new DelayResponse(request.timeoutMs(), timeIn, Instant.now(), elapsedMs,
                Thread.currentThread().getName());
    }
}
