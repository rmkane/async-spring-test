package org.acme.common.webmvc;

import java.util.concurrent.CompletableFuture;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.acme.common.core.service.DelayService;
import org.acme.common.core.web.ApiPaths;
import org.acme.common.core.web.openapi.ApiDocs;
import org.acme.common.core.web.openapi.DelayApiResponses;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Spring MVC. Returning a {@link CompletableFuture} switches the request to
 * servlet async processing: the Tomcat thread goes back to the pool and the
 * response is written when the future completes.
 */
@RestController
@RequestMapping(ApiPaths.BASE)
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
@Tag(name = ApiDocs.DELAY_TAG)
public class DelayController {

    private final DelayService delayService;

    public DelayController(DelayService delayService) {
        this.delayService = delayService;
    }

    @Operation(
            operationId = "delayBlocking",
            summary = "Sleep on the Tomcat request thread" + ApiDocs.DEFAULT_MARK,
            description = """
                    The classic Spring MVC style. The request thread is held for the whole \
                    delay, so at most `server.tomcat.threads.max` (default 200) requests are \
                    served at once; the rest queue.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.BLOCKING)
    public DelayResponse blocking(@RequestBody DelayRequest request) {
        return delayService.blocking(request);
    }

    @Operation(
            operationId = "delayVirtualThreads",
            summary = "Sleep on a virtual thread (servlet async)",
            description = """
                    Releases the Tomcat thread and sleeps on a new virtual thread.""" + ApiDocs.VIRTUAL_THREADS_NOTE)
    @DelayApiResponses
    @PostMapping(ApiPaths.VIRTUAL_THREADS)
    public CompletableFuture<DelayResponse> virtualThreads(@RequestBody DelayRequest request) {
        return delayService.onVirtualThread(request);
    }

    @Operation(
            operationId = "delayNonBlocking",
            summary = "Wait on a timer (servlet async + CompletableFuture)",
            description = """
                    Releases the Tomcat thread and completes a CompletableFuture from a \
                    scheduled timer. No thread waits, so concurrency is bounded by \
                    `server.tomcat.max-connections` (default 8192), not by threads.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.NON_BLOCKING)
    public CompletableFuture<DelayResponse> nonBlocking(@RequestBody DelayRequest request) {
        return delayService.scheduled(request);
    }
}
