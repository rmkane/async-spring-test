package org.acme.common.webflux;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.acme.common.core.service.DelayService;
import org.acme.common.core.web.ApiPaths;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@RestController
@RequestMapping(ApiPaths.BASE)
@CrossOrigin(origins = "${app.cors.allowed-origins:*}")
public class DelayController {

    private final DelayService delayService;

    public DelayController(DelayService delayService) {
        this.delayService = delayService;
    }

    /**
     * Non-blocking: Mono.delay schedules a timer and releases the thread, so
     * thousands of in-flight requests share a handful of threads.
     */
    @PostMapping(ApiPaths.DELAY)
    public Mono<DelayResponse> delay(@RequestBody DelayRequest request) {
        return Mono.defer(() -> {
            var timer = delayService.start(request);
            return Mono.delay(timer.delay()).map(tick -> timer.finish());
        });
    }

    /**
     * Blocking, for comparison: the sleep holds a boundedElastic thread for the
     * whole delay (that pool is capped at 10 × CPU cores by default).
     */
    @PostMapping(ApiPaths.DELAY_BLOCKING)
    public Mono<DelayResponse> delayBlocking(@RequestBody DelayRequest request) {
        return Mono.fromCallable(() -> delayService.process(request))
                .subscribeOn(Schedulers.boundedElastic());
    }
}
