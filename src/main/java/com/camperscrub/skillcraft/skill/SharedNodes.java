package com.camperscrub.skillcraft.skill;

/**
 * Nodes every skill's tree has, with the same id and meaning in each: Quick Recovery shortens the
 * super ability's cooldown and Mastery, the level 1000 capstone, halves it. Each skill's
 * {@code *Nodes} class has its own copies ({@code MiningNodes.MASTERY} and so on); each skill's
 * "Extended …" node has a different id, so it's only in its {@code *Nodes} class.
 */
public final class SharedNodes {

    private static final String QUICK_RECOVERY = "quick_recovery";
    private static final String MASTERY = "mastery";

    private SharedNodes() {
    }

    public static NodeRef quickRecovery(Skill skill) {
        return new NodeRef(skill, QUICK_RECOVERY);
    }

    public static NodeRef mastery(Skill skill) {
        return new NodeRef(skill, MASTERY);
    }
}
