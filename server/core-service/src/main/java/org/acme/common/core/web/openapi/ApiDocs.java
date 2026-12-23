package org.acme.common.core.web.openapi;

import org.acme.common.core.model.DelayRequest;

/** OpenAPI text shared by both servers, so their docs stay consistent. */
public final class ApiDocs {

    public static final String DELAY_TAG = "Delay";
    public static final String DELAY_TAG_DESCRIPTION =
            "Wait for the requested time, then report when processing started and finished. "
                    + "Send many requests at once to compare how each server handles concurrent waits.";

    public static final String DELAY_COMPLETED = "Delay completed; timing of the request.";
    public static final String INVALID_REQUEST = "timeoutMs is out of range (0-" + DelayRequest.MAX_TIMEOUT_MS + " ms).";

    private ApiDocs() {
    }
}
