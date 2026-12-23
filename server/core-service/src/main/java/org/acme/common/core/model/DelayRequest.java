package org.acme.common.core.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Incoming payload: how long the server should wait, in milliseconds.
 */
@Schema(description = "How long the server should wait before responding.")
public record DelayRequest(
        @Schema(description = "Delay in milliseconds.",
                example = "1000",
                minimum = "0",
                maximum = "" + DelayRequest.MAX_TIMEOUT_MS,
                requiredMode = Schema.RequiredMode.REQUIRED)
        long timeoutMs) {

    /** Upper bound on a single delay, so a bad payload cannot hold a request forever. */
    public static final long MAX_TIMEOUT_MS = 60_000;
}
