package me.fukudck.vex.entity;

/**
 * Tunable values for {@link PolymerWitherEntity}. Everything the boss reads at runtime
 * lives here as a {@code public static} field so it can be tweaked in one place (or live
 * from a command / future config file) without touching the AI code.
 *
 * <p>The boss uses the <em>vanilla</em> wither movement and skull attacks; only the custom
 * skill layer and a few combat tweaks are configured here.
 */
public final class PolymerWitherConfig {

    private PolymerWitherConfig() {}

    // ── Attributes (applied at registration via createAttributes) ──────────────
    public static double maxHealth = 300.0;
    public static double armor = 6.0;
    public static double movementSpeed = 0.6;
    public static double flyingSpeed = 0.6;
    public static double followRange = 48.0;

    // ── Phase thresholds (fraction of max health) ──────────────────────────────
    public static float phase2Threshold = 0.75f; // enters phase 2 at/below this
    public static float phase3Threshold = 0.4f; // enters phase 3 (enrage) at/below this

    // ── Combat tweaks ────────────────────────────────────────────────────────────
    public static float enrageDamageMultiplier = 2.0f; // scales skull + skill damage in phase 3
    // Damage taken from arrows while below 50% HP (powered). 0.5 = 50% less damage.
    public static float poweredArrowDamageMultiplier = 0.5f;

    // ── Skill scheduling ─────────────────────────────────────────────────────────
    public static int skillIntervalTicks = 200;
    public static int skillIntervalEnraged = 90;

    // Skull Rain
    public static int skullRainCount = 14;
    public static float skullRainRadius = 8.0f;
    public static float skullRainHeight = 15.0f;

    // Slanted Reckoning
    public static float slamExplosionPower = 1.0f;
    public static float slamCloudRadius = 3.5f;
    public static int slamCloudDuration = 120;
    public static int slamHarmingAmplifier = 0; // Instant Damage level (0 = Instant Damage I)

    // Soul Drain
    public static int soulDrainDuration = 100;
    public static double soulDrainStrength = 0.05;

    // Wither Cage
    public static int witherCageCount = 6;
    public static float witherCageRadius = 6.0f;

    // Death Mark
    public static int deathMarkDelay = 100;            // 5s @ 20 tps
    public static double deathMarkEscapeDistance = 4.0; // must travel this far to survive
    public static float deathMarkExplosionPower = 4.0f;

    // ── Death finale ──────────────────────────────────────────────────────────────
    public static int deathDurationTicks = 60;   // length of the explosive death throes
    public static int deathSkullsPerTick = 2;    // skulls sprayed each active tick
    public static float deathExplosionPower = 4.0f;
}
