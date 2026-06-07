package me.fukudck.vex.entity.boss;

/**
 * Health-gated combat phases for the overhauled Wither boss. Phases are cumulative:
 * a phase's abilities include everything unlocked by earlier phases (checked via ordinal).
 */
public enum WitherPhase {
    HOVER,
    SLAM,
    STRAFE,
    DASH,
    DOUBLE_DASH,
    CHAOS;

    public static WitherPhase fromHealthRatio(float ratio) {
        if (ratio > 0.83f) {
            return HOVER;
        }
        if (ratio > 0.66f) {
            return SLAM;
        }
        if (ratio > 0.50f) {
            return STRAFE;
        }
        if (ratio > 0.33f) {
            return DASH;
        }
        if (ratio > 0.17f) {
            return DOUBLE_DASH;
        }
        return CHAOS;
    }

    public boolean isAtLeast(WitherPhase other) {
        return this.ordinal() >= other.ordinal();
    }
}
