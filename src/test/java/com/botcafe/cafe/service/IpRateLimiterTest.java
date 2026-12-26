package com.botcafe.cafe.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IpRateLimiterTest {

    @Test
    void blocksSecondOrderWithinCooldownWindow() {
        IpRateLimiter limiter = new IpRateLimiter(10);

        assertThat(limiter.checkAndRecordOrder("127.0.0.1")).isZero();
        assertThat(limiter.checkAndRecordOrder("127.0.0.1")).isPositive();
        assertThat(limiter.checkAndRecordOrder("127.0.0.2")).isZero();
    }
}
