package org.acme.common.core.model;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Result of a delay call.
 *
 * @param requestedTimeoutMs the delay requested by the client
 * @param timeIn             when processing started
 * @param timeOut            when processing finished
 * @param processingTimeMs   wall-clock time between timeIn and timeOut
 * @param thread             name of the thread that finished the request
 */
@Schema(description = "Timing of a completed delay request.")
public record DelayResponse(
        @Schema(description = "Delay requested by the client, in milliseconds.", example = "1000")
        long requestedTimeoutMs,

        @Schema(description = "When the server started processing the request.",
                example = "2026-12-23T01:13:57.716788834Z")
        Instant timeIn,

        @Schema(description = "When the server finished processing the request.",
                example = "2026-12-23T01:13:58.718960011Z")
        Instant timeOut,

        @Schema(description = "Wall-clock time between timeIn and timeOut, in milliseconds.", example = "1002")
        long processingTimeMs,

        @Schema(description = "Thread that finished the request. Shows which pool did the work: "
                + "http-nio-* (Tomcat), boundedElastic-* or parallel-* (Reactor timer).",
                example = "parallel-3")
        String thread) {
}
