package org.acme.common.core.service;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.springframework.stereotype.Service;

/**
 * Shared by both servers. {@link #process} sleeps on the calling thread;
 * {@link #start} lets a non-blocking caller wait without holding a thread.
 */
@Service
public class DelayService {

    /** Validates the request and starts the clock. */
    public DelayTimer start(DelayRequest request) {
        long timeoutMs = request.timeoutMs();
        if (timeoutMs < 0 || timeoutMs > DelayRequest.MAX_TIMEOUT_MS) {
            throw new IllegalArgumentException(
                    "timeoutMs must be between 0 and " + DelayRequest.MAX_TIMEOUT_MS + ", was " + timeoutMs);
        }
        return new DelayTimer(request);
    }

    /** Blocking: holds the calling thread for the whole delay. */
    public DelayResponse process(DelayRequest request) {
        DelayTimer timer = start(request);
        try {
            Thread.sleep(timer.delay());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while sleeping", e);
        }
        return timer.finish();
    }
}
