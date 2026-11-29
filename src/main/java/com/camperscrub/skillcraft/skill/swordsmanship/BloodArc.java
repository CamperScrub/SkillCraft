package com.camperscrub.skillcraft.skill.swordsmanship;

import com.camperscrub.skillcraft.feedback.BallisticArc;
import com.camperscrub.skillcraft.particle.SkillCraftParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

/** The stream of blood flung from a dying mob onto each mob its bleed spreads to. */
final class BloodArc {

    /** How long the middle of the stream takes to land, in ticks. The spread bleed starts then. */
    static final int FLIGHT_TICKS = 14;

    private static final int DROPS = 8;
    private static final double JITTER = 0.15; // so the drops don't all follow the same line

    private BloodArc() {
    }

    static void fling(ServerLevel level, LivingEntity from, LivingEntity to) {
        double startX = from.getX();
        double startY = from.getY() + from.getBbHeight() * 0.6;
        double startZ = from.getZ();
        double dx = to.getX() - startX;
        double dy = to.getY() + to.getBbHeight() * 0.6 - startY;
        double dz = to.getZ() - startZ;
        RandomSource random = level.getRandom();
        for (int drop = 0; drop < DROPS; drop++) {
            // 11 to 18 ticks: launched together, the drops string out into a stream
            int ticks = FLIGHT_TICKS - 3 + drop;
            BallisticArc.Velocity velocity = BallisticArc.launch(
                    dx + (random.nextDouble() - 0.5) * JITTER, dy, dz + (random.nextDouble() - 0.5) * JITTER,
                    ticks, SkillCraftParticles.BLOOD_DROP_GRAVITY, SkillCraftParticles.BLOOD_DROP_FRICTION);
            // A count of 0 makes the last four numbers an exact velocity (times 1.0), not a random spread
            level.sendParticles(SkillCraftParticles.BLOOD_DROP, startX, startY, startZ,
                    0, velocity.x(), velocity.y(), velocity.z(), 1.0);
        }
    }
}
