package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.xp.XpAward;
import com.camperscrub.skillcraft.xp.XpListener;
import net.minecraft.world.entity.player.Player;

/**
 * "✦ Vein Miner unlocked!" in the action bar when a level-up reaches a capstone's milestone. The
 * milestone's title and fireworks come from {@link LevelUpFeedback}; this just names the reward.
 */
public final class CapstoneMessages implements XpListener {

    private final ActionBar actionBar;

    public CapstoneMessages(ActionBar actionBar) {
        this.actionBar = actionBar;
    }

    @Override
    public void onXpAwarded(Player player, XpAward award) {
        if (!award.leveledUp()) {
            return;
        }
        SkillTree tree = SkillTrees.of(award.skill());
        for (Capstone capstone : tree.capstones()) {
            if (capstone.level() > award.oldLevel() && capstone.level() <= award.newLevel()) {
                actionBar.show(player, TreeMessages.capstoneUnlocked(tree, capstone));
            }
        }
    }
}
