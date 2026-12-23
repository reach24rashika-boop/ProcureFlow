package com.rashikayadav.procureflow.security;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class LoginRateLimiterTests {
    @Test
    void blocksAnAddressAfterTenAttemptsWithoutBlockingAnotherAddress() {
        LoginRateLimiter limiter = new LoginRateLimiter();
        for (int attempt = 0; attempt < 10; attempt++) assertThat(limiter.tryAcquire("192.0.2.10")).isTrue();
        assertThat(limiter.tryAcquire("192.0.2.10")).isFalse();
        assertThat(limiter.tryAcquire("192.0.2.11")).isTrue();
    }
}
