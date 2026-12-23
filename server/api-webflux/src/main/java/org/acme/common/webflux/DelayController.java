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
            operationId = "delay",
            summary = "Wait without blocking a thread (Mono.delay)",
            description = """
                    Schedules a timer for `timeoutMs` and releases the thread. No thread is held \
                    while waiting, so thousands of concurrent requests share a few Reactor threads.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.DELAY)
    public Mono<DelayResponse> delay(@RequestBody DelayRequest request) {
        return Mono.defer(() -> {
            var timer = delayService.start(request);
            return Mono.delay(timer.delay()).map(tick -> timer.finish());
        });
    }

    @Operation(
            operationId = "delayBlocking",
            summary = "Wait, blocking a boundedElastic thread",
            description = """
                    For comparison: sleeps on a `boundedElastic` thread for `timeoutMs`. That pool \
                    is capped at 10 × CPU cores by default, so concurrent requests beyond the cap queue.""")
    @DelayApiResponses
    @PostMapping(ApiPaths.DELAY_BLOCKING)
    public Mono<DelayResponse> delayBlocking(@RequestBody DelayRequest request) {
        return Mono.fromCallable(() -> delayService.process(request))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
