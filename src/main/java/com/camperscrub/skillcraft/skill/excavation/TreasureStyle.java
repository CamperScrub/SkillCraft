package com.camperscrub.skillcraft.skill.excavation;

/** How each treasure tier looks and sounds. Pure logic: no Minecraft classes. */
public final class TreasureStyle {

    private static final float BASE_PITCH = 0.7f;
    private static final float MAX_PITCH = 2.0f; // Minecraft's highest

    private TreasureStyle() {
    }

    /** The tier's colour as 0xRRGGBB: grey, green, blue, purple, gold, pink. */
    public static int colour(TreasureTier tier) {
        return switch (tier) {
            case COMMON -> 0xD8D8D8;
            case UNCOMMON -> 0x55FF55;
            case RARE -> 0x55AAFF;
            case EPIC -> 0xC060FF;
            case LEGENDARY -> 0xFFAA00;
            case MYTHIC -> 0xFF55FF;
        };
    }

    /** How many sparkles ring the hole: 6 for Common, 6 more per tier. */
    public static int sparkles(TreasureTier tier) {
        return 6 + 6 * tier.ordinal();
    }

    /**
     * The bell's pitch for a tier: {@code BASE_PITCH} for Common and a major third (four
     * semitones, ×2^(4/12)) higher for each tier above it, capped at Minecraft's highest pitch.
     */
    public static float pitch(TreasureTier tier) {
        double semitones = tier.ordinal() * 4;
        return (float) Math.min(MAX_PITCH, BASE_PITCH * Math.pow(2, semitones / 12.0));
    }
}
