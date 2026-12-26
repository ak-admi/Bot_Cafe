package com.botcafe.cafe.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IpRateLimiter {

    private final Duration cooldown;
    private final Map<String, Instant> lastOrderByIp = new ConcurrentHashMap<>();

    public IpRateLimiter(@Value("${cafe.rate-limit.order-cooldown-minutes:10}") long cooldownMinutes) {
        this.cooldown = Duration.ofMinutes(Math.max(0, cooldownMinutes));
    }

    /**
     * Records a new order attempt for an IP if outside the cooldown window.
     *
     * @return remaining seconds to wait if rate-limited, or 0 if allowed.
     */
    public long checkAndRecordOrder(String clientIp) {
        if (cooldown.isZero()) {
            return 0;
        }
        Instant now = Instant.now();
        Instant[] blockedUntil = new Instant[1];

        lastOrderByIp.compute(clientIp, (ip, lastOrder) -> {
            if (lastOrder != null) {
                Instant nextAllowed = lastOrder.plus(cooldown);
                if (now.isBefore(nextAllowed)) {
                    blockedUntil[0] = nextAllowed;
                    return lastOrder;
                }
            }
            return now;
        });

        if (blockedUntil[0] != null) {
            return Math.max(1, Duration.between(now, blockedUntil[0]).getSeconds());
        }
        return 0;
    }
}
