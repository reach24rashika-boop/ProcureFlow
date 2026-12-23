package com.rashikayadav.procureflow.security;

import org.springframework.stereotype.Component;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
public class LoginRateLimiter {
    private static final int MAX_ATTEMPTS = 10;
    private static final int MAX_BUCKETS = 20_000;
    private static final long WINDOW_MILLIS = Duration.ofMinutes(15).toMillis();
    private final Map<String, Window> windows = new HashMap<>();

    public synchronized boolean tryAcquire(String remoteAddress) {
        long now = System.currentTimeMillis();
        windows.entrySet().removeIf(entry -> now - entry.getValue().startedAt >= WINDOW_MILLIS);
        String key = remoteAddress == null || remoteAddress.isBlank() ? "unknown" : remoteAddress;
        Window window = windows.get(key);
        if (window == null) {
            if (windows.size() >= MAX_BUCKETS) return false;
            window = new Window(now);
            windows.put(key, window);
        }
        if (window.attempts >= MAX_ATTEMPTS) return false;
        window.attempts++;
        return true;
    }

    private static final class Window {
        private final long startedAt;
        private int attempts;
        private Window(long startedAt) { this.startedAt = startedAt; }
    }
}
