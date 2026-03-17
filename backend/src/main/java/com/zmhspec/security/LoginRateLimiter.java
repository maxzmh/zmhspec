package com.zmhspec.security;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class LoginRateLimiter {

    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_DURATION_SECONDS = 15 * 60; // 15 minutes

    private final ConcurrentMap<String, AttemptInfo> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String ip) {
        AttemptInfo info = attempts.get(ip);
        if (info == null) return false;

        if (info.blockedUntil != null && Instant.now().isBefore(info.blockedUntil)) {
            return true;
        }

        if (info.blockedUntil != null && Instant.now().isAfter(info.blockedUntil)) {
            attempts.remove(ip);
            return false;
        }

        return false;
    }

    public void recordFailedAttempt(String ip) {
        attempts.compute(ip, (key, info) -> {
            if (info == null) {
                info = new AttemptInfo();
            }
            info.failCount++;
            if (info.failCount >= MAX_ATTEMPTS) {
                info.blockedUntil = Instant.now().plusSeconds(BLOCK_DURATION_SECONDS);
            }
            return info;
        });
    }

    public void recordSuccessfulAttempt(String ip) {
        attempts.remove(ip);
    }

    private static class AttemptInfo {
        int failCount = 0;
        Instant blockedUntil;
    }
}
