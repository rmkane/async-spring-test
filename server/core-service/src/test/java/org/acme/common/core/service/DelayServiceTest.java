package org.acme.common.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.IntStream;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DelayServiceTest {

    private final DelayService service = new DelayService();

    @AfterEach
    void close() {
        service.close();
    }

    @Test
    void blockingSleepsOnCallingThread() {
        DelayResponse response = service.blocking(new DelayRequest(100));

        assertThat(response.requestedTimeoutMs()).isEqualTo(100);
        assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(100);
        assertThat(response.timeOut()).isAfterOrEqualTo(response.timeIn());
        assertThat(response.thread()).isEqualTo(Thread.currentThread().getName());
    }

    @Test
    void virtualThreadSleepsOffTheCallingThread() throws Exception {
        DelayResponse response = service.onVirtualThread(new DelayRequest(50)).get(5, TimeUnit.SECONDS);

        assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(50);
        assertThat(response.thread()).startsWith(DelayService.VIRTUAL_THREAD_PREFIX);
    }

    @Test
    void scheduledCompletesFromTimerThread() throws Exception {
        DelayResponse response = service.scheduled(new DelayRequest(50)).get(5, TimeUnit.SECONDS);

        assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(50);
        assertThat(response.thread()).startsWith(DelayService.TIMER_THREAD_PREFIX);
    }

    @Test
    void scheduledRunsManyDelaysConcurrentlyOnOneThread() {
        List<CompletableFuture<DelayResponse>> futures = IntStream.range(0, 1000)
                .mapToObj(i -> service.scheduled(new DelayRequest(200)))
                .toList();
        long start = System.nanoTime();
        List<DelayResponse> responses = futures.stream().map(CompletableFuture::join).toList();

        assertThat(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)).isLessThan(2_000);
        assertThat(responses).extracting(DelayResponse::thread).containsOnly(DelayService.TIMER_THREAD_PREFIX + "0");
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, DelayRequest.MAX_TIMEOUT_MS + 1})
    void everyStrategyRejectsOutOfRangeTimeoutSynchronously(long timeoutMs) {
        DelayRequest request = new DelayRequest(timeoutMs);
        List<Function<DelayRequest, ?>> strategies =
                List.of(service::blocking, service::onVirtualThread, service::scheduled, service::start);

        for (Function<DelayRequest, ?> strategy : strategies) {
            assertThatThrownBy(() -> strategy.apply(request)).isInstanceOf(IllegalArgumentException.class);
        }
    }
}
