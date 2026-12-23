package org.acme.common.core.web.openapi;

import org.acme.common.core.model.DelayRequest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** OpenAPI text shared by both servers, so their docs stay consistent. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ApiDocs {

    public static final String DELAY_TAG = "Delay";
    public static final String DELAY_TAG_DESCRIPTION =
            "Wait for the requested time, then report when processing started and finished. "
                    + "Each endpoint waits a different way; send many requests at once to compare them. "
                    + "The same paths exist on both servers.";

    public static final String DELAY_COMPLETED = "Delay completed; timing of the request.";
    public static final String INVALID_REQUEST =
            "timeoutMs is out of range (0-" + DelayRequest.MAX_TIMEOUT_MS + " ms).";

    /** Appended to the summary of the strategy that is idiomatic for the server. */
    public static final String DEFAULT_MARK = " (default)";

    public static final String VIRTUAL_THREADS_NOTE = """
             Virtual threads are cheap, so blocking code scales without a reactive rewrite; \
            each sleep still occupies one (virtual) thread.""";
}
