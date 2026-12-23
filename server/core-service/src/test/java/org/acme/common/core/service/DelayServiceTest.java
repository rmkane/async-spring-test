package org.acme.common.core.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.acme.common.core.model.DelayRequest;
import org.acme.common.core.model.DelayResponse;
import org.junit.jupiter.api.Test;

class DelayServiceTest {

    private final DelayService service = new DelayService();

    @Test
    void sleepsForRequestedTime() {
        DelayResponse response = service.process(new DelayRequest(100));

        assertThat(response.requestedTimeoutMs()).isEqualTo(100);
        assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(100);
        assertThat(response.timeOut()).isAfterOrEqualTo(response.timeIn());
    }

    @Test
    void timerMeasuresTimeUntilFinish() throws InterruptedException {
        DelayTimer timer = service.start(new DelayRequest(50));
        Thread.sleep(60);
        DelayResponse response = timer.finish();

        assertThat(timer.delay().toMillis()).isEqualTo(50);
        assertThat(response.processingTimeMs()).isGreaterThanOrEqualTo(60);
    }

    @Test
    void rejectsNegativeTimeout() {
        assertThatThrownBy(() -> service.start(new DelayRequest(-1)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsTimeoutAboveMax() {
        assertThatThrownBy(() -> service.process(new DelayRequest(DelayRequest.MAX_TIMEOUT_MS + 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
