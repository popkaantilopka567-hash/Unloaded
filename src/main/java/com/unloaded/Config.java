package com.unloaded;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    // ---- general ----
    public static final ModConfigSpec.IntValue MIN_DELAY_SECONDS = B
            .comment("Minimum seconds between encounters for one player")
            .defineInRange("minDelaySeconds", 180, 5, 86400);

    public static final ModConfigSpec.IntValue MAX_DELAY_SECONDS = B
            .comment("Maximum seconds between encounters for one player")
            .defineInRange("maxDelaySeconds", 900, 5, 86400);

    public static final ModConfigSpec.IntValue E0JAR_CHANCE = B
            .comment("Chance (percent) that the next encounter is e0jar instead of 0x00")
            .defineInRange("e0jarChancePercent", 50, 0, 100);

    public static final ModConfigSpec.BooleanValue OVERWORLD_ONLY = B
            .comment("Only appear in the Overworld")
            .define("overworldOnly", true);

    // ---- 0x00 ----
    public static final ModConfigSpec.IntValue ZERO_LIFETIME_SECONDS = B
            .comment("0x00: how long it stays before disappearing")
            .defineInRange("zeroLifetimeSeconds", 10, 1, 600);

    public static final ModConfigSpec.IntValue ZERO_VANISH_DISTANCE = B
            .comment("0x00: disappears if a player gets closer than this many blocks")
            .defineInRange("zeroVanishDistance", 20, 2, 256);

    // ---- e0jar ----
    public static final ModConfigSpec.DoubleValue NOTICE_ANGLE = B
            .comment("e0jar: how close to the centre of the screen (degrees) it must be, with a clear line of sight, to count as noticed")
            .defineInRange("e0jarNoticeAngleDegrees", 12.0, 1.0, 60.0);

    public static final ModConfigSpec.IntValue E0JAR_WAIT_SECONDS = B
            .comment("e0jar: disappears if the player has not noticed it within this many seconds")
            .defineInRange("e0jarWaitSeconds", 60, 5, 600);

    public static final ModConfigSpec.IntValue E0JAR_CHASE_TIMEOUT_SECONDS = B
            .comment("e0jar: gives up and disappears if it hasn't caught up after this many seconds of chasing")
            .defineInRange("e0jarChaseTimeoutSeconds", 90, 5, 600);

    public static final ModConfigSpec.DoubleValue E0JAR_CATCH_DISTANCE = B
            .comment("e0jar: disappears when it gets this close (blocks)")
            .defineInRange("e0jarCatchDistance", 3.0, 1.5, 32.0);

    public static final ModConfigSpec.DoubleValue E0JAR_SPEED = B
            .comment("e0jar: run speed multiplier (1.0 is roughly sprinting-player speed)")
            .defineInRange("e0jarSpeed", 1.0, 0.3, 4.0);

    public static final ModConfigSpec SPEC = B.build();
}
