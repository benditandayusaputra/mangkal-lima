package id.mangkal.common;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public final class Ids {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final ReentrantLock LOCK = new ReentrantLock();
    private static final Clock SYSTEM = Clock.systemUTC();
    private static final int TIMESTAMP_SHIFT = 16;
    private static final long VERSION_7 = 0x7000L;
    private static final long MAX_SEQUENCE = 0x0FFFL;
    private static final long SEQUENCE_SEED_MASK = 0x03FFL;
    private static final long VARIANT_BITS = 0x8000_0000_0000_0000L;
    private static final long RANDOM_B_MASK = 0x3FFF_FFFF_FFFF_FFFFL;

    private static long lastMillis;
    private static long sequence;

    private Ids() {}

    public static UUID newId() {
        long millis;
        long counter;
        LOCK.lock();
        try {
            millis = Math.max(SYSTEM.millis(), lastMillis);
            if (millis == lastMillis) {
                sequence++;
            } else {
                sequence = RANDOM.nextLong() & SEQUENCE_SEED_MASK;
            }
            if (sequence > MAX_SEQUENCE) {
                millis++;
                sequence = 0;
            }
            lastMillis = millis;
            counter = sequence;
        } finally {
            LOCK.unlock();
        }
        long most = (millis << TIMESTAMP_SHIFT) | VERSION_7 | counter;
        long least = VARIANT_BITS | (RANDOM.nextLong() & RANDOM_B_MASK);
        return new UUID(most, least);
    }
}
