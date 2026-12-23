package org.acme.common.webflux;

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
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * Spring WebFlux. Handlers run on the Netty event loop, which must never
 * block, so blocking work is always moved to another thread. Validation runs
 * inside {@link Mono#defer} so a bad request becomes an error signal (400).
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
            summary = "Sleep on a boundedElastic thread",
            description = """
                    The standard way to call blocking code from WebFlux: offload it to the \
                    `boundedElastic` scheduler. That pool is capped at 10 × CPU cores by \
                    default, so concurrent requests beyond the cap queue.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.BLOCKING)
    public Mono<DelayResponse> blocking(@RequestBody DelayRequest request) {
        return Mono.fromCallable(() -> delayService.blocking(request))
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Operation(
            operationId = "delayVirtualThreads",
            summary = "Sleep on a virtual thread (Mono.fromFuture)",
            description = """
                    Offloads the blocking sleep to a new virtual thread instead of \
                    `boundedElastic`, so there is no pool cap.""" + ApiDocs.VIRTUAL_THREADS_NOTE)
    @DelayApiResponses
    @PostMapping(ApiPaths.VIRTUAL_THREADS)
    public Mono<DelayResponse> virtualThreads(@RequestBody DelayRequest request) {
        return Mono.defer(() -> Mono.fromFuture(delayService.onVirtualThread(request)));
    }

    @Operation(
            operationId = "delayNonBlocking",
            summary = "Wait on a timer (Mono.delay)" + ApiDocs.DEFAULT_MARK,
            description = """
                    The idiomatic WebFlux style. Mono.delay schedules a timer and releases \
                    the thread; no thread is held while waiting, so thousands of concurrent \
                    requests share a few Reactor threads.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.NON_BLOCKING)
    public Mono<DelayResponse> nonBlocking(@RequestBody DelayRequest request) {
        return Mono.defer(() -> {
            var timer = delayService.start(request);
            return Mono.delay(timer.delay()).map(tick -> timer.finish());
        });
    }
}
