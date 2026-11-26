package id.mangkal.planner;

import java.time.LocalDate;
import java.util.UUID;

public final class FairnessOrder {

    private static final long GOLDEN_GAMMA = 0x9E37_79B9_7F4A_7C15L;
    private static final long MIX_A = 0xBF58_476D_1CE4_E5B9L;
    private static final long MIX_B = 0x94D0_49BB_1331_11EBL;
    private static final int SHIFT_A = 30;
    private static final int SHIFT_B = 27;
    private static final int SHIFT_C = 31;

    private FairnessOrder() {}

    public static long key(UUID vendorId, LocalDate date) {
        long seed = vendorId.getMostSignificantBits() ^ Long.rotateLeft(vendorId.getLeastSignificantBits(), SHIFT_B);
        long mixed = seed + date.toEpochDay() * GOLDEN_GAMMA;
        mixed = (mixed ^ (mixed >>> SHIFT_A)) * MIX_A;
        mixed = (mixed ^ (mixed >>> SHIFT_B)) * MIX_B;
        return mixed ^ (mixed >>> SHIFT_C);
    }
}
