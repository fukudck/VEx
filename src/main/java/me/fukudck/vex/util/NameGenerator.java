package me.fukudck.vex.util;

import java.util.Random;

public class NameGenerator {
    private static final String[] FIRST = {
        "ancient", "broken", "clouded", "distant", "emerald", "faded",
        "golden", "hollow", "iron", "jade", "keen", "lost",
        "mystic", "noble", "onyx", "pale", "quiet", "ruined",
        "sacred", "twilight", "umbral", "verdant", "withered", "zealous"
    };

    private static final String[] LAST = {
        " Altar", " Arch", " Beacon", " Cairn", " Dell", " Dune",
        " Expanse", " Ford", " Gate", " Hollow", " Isle", " Keep",
        " Lair", " Mound", " Nexus", " Oak", " Peak", " Quarry",
        " Ridge", " Spire", " Tower", " Urn", " Vale", " Watch"
    };

    private static final Random RANDOM = new Random();

    public static String generateName() {
        String first = FIRST[RANDOM.nextInt(FIRST.length)];
        String last = LAST[RANDOM.nextInt(LAST.length)];
        return Character.toUpperCase(first.charAt(0)) + first.substring(1) + last;
    }
}
