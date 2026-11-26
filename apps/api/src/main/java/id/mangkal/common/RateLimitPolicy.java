package id.mangkal.common;

import java.time.Duration;

public enum RateLimitPolicy {
    GENERAL(120, Duration.ofMinutes(1)),
    LOGIN_PER_IP(5, Duration.ofMinutes(1)),
    LOGIN_PER_ACCOUNT(20, Duration.ofHours(1)),
    REGISTER_PER_IP(3, Duration.ofHours(1)),
    LOGIN_LINK_PER_PHONE(3, Duration.ofHours(1)),
    SIMULATOR_PER_IP(10, Duration.ofHours(1)),
    PASSKEY_PER_IP(10, Duration.ofMinutes(1));

    private final int capacity;
    private final Duration window;

    RateLimitPolicy(int capacity, Duration window) {
        this.capacity = capacity;
        this.window = window;
    }

    public int capacity() {
        return capacity;
    }

    public Duration window() {
        return window;
    }
}
