package org.acme.common.core.model;

import java.time.Instant;

/**
 * Result of a delay call.
 *
 * @param requestedTimeoutMs the sleep requested by the client
 * @param timeIn             when processing started
 * @param timeOut            when processing finished
 * @param processingTimeMs   wall-clock time between timeIn and timeOut
 * @param thread             name of the thread that did the sleep
 */
public record DelayResponse(
        long requestedTimeoutMs,
        Instant timeIn,
        Instant timeOut,
        long processingTimeMs,
        String thread) {
}
