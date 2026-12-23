package org.acme.common.core.service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

/**
 * The ways to wait, shared by both servers. Each method validates the request
 * synchronously (throwing {@link IllegalArgumentException}), so errors map to
 * 400 before any async work starts.
 *
 * <ul>
 *   <li>{@link #blocking}: sleeps on the calling thread.</li>
 *   <li>{@link #onVirtualThread}: sleeps on a new virtual thread.</li>
 *   <li>{@link #scheduled}: completes from a timer; no thread waits.</li>
 * </ul>
 * For a framework's own timer (e.g. {@code Mono.delay}), use {@link #start}.
 */
@Slf4j
@Service
public class DelayService implements AutoCloseable {

    /** Prefix of the virtual threads that run {@link #onVirtualThread} sleeps. */
    public static final String VIRTUAL_THREAD_PREFIX = "virtual-";

    /** Prefix of the timer thread that completes {@link #scheduled} delays. */
    public static final String TIMER_THREAD_PREFIX = "delay-timer-";

    private final ExecutorService virtualThreads = Executors.newThreadPerTaskExecutor(
            Thread.ofVirtual().name(VIRTUAL_THREAD_PREFIX, 0).factory());

    /** One thread is enough: it only builds responses when timers fire. */
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(
            Thread.ofPlatform().name(TIMER_THREAD_PREFIX, 0).daemon().factory());

    /** Validates the request and starts the clock. */
    public DelayTimer start(DelayRequest request) {
        long timeoutMs = request.timeoutMs();
        if (timeoutMs < 0 || timeoutMs > DelayRequest.MAX_TIMEOUT_MS) {
            throw new IllegalArgumentException(
                    "timeoutMs must be between 0 and " + DelayRequest.MAX_TIMEOUT_MS + ", was " + timeoutMs);
        }
        log.debug("Delay of {} ms started on {}", timeoutMs, Thread.currentThread().getName());
        return new DelayTimer(request);
    }

    /** Holds the calling thread for the whole delay. */
    public DelayResponse blocking(DelayRequest request) {
        return start(request).sleepThenFinish();
    }

    /** Sleeps on a new virtual thread; the caller gets a future and its thread is free. */
    public CompletableFuture<DelayResponse> onVirtualThread(DelayRequest request) {
        DelayTimer delay = start(request);
        return CompletableFuture.supplyAsync(delay::sleepThenFinish, virtualThreads);
    }

    /** Completes from a timer when the delay ends; no thread waits in between. */
    public CompletableFuture<DelayResponse> scheduled(DelayRequest request) {
        DelayTimer delay = start(request);
        CompletableFuture<DelayResponse> result = new CompletableFuture<>();
        ScheduledFuture<?> task = timer.schedule(
                () -> result.complete(delay.finish()), delay.delay().toMillis(), TimeUnit.MILLISECONDS);
        // Client went away: drop the timer too.
        result.whenComplete((response, error) -> {
            if (result.isCancelled()) {
                task.cancel(false);
            }
        });
        return result;
    }

    @Override
    public void close() {
        log.info("Shutting down delay timer and virtual-thread executor");
        timer.shutdownNow();
        virtualThreads.shutdownNow();
    }
}
