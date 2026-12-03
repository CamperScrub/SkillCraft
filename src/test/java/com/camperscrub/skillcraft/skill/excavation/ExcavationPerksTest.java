package com.camperscrub.skillcraft.skill.excavation;

import com.camperscrub.skillcraft.proc.ChanceSource;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.world.BlockShapes;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ExcavationPerksTest {

    @Test
    void craterIsAFiveBlockDiscThreeDeep() {
        BlockPos centre = new BlockPos(10, 64, 10);
        List<BlockPos> crater = BlockShapes.crater(centre, 5, 3);
        assertEquals(crater.size(), new HashSet<>(crater).size()); // no repeats
        assertEquals(3 * 97, crater.size()); // 97 columns in a rounded 5-block disc, 3 layers
        assertEquals(centre, crater.getFirst()); // the block looked at goes first
        assertTrue(crater.contains(centre.offset(5, 0, 0)));
        assertTrue(crater.contains(centre.offset(0, -2, 0)));
        assertFalse(crater.contains(centre.offset(0, -3, 0))); // only 3 deep
        assertFalse(crater.contains(centre.offset(0, 1, 0)));  // nothing above
        assertFalse(crater.contains(centre.offset(5, 0, 5)));  // rounded corners
        for (int i = 1; i < crater.size(); i++) {
            assertTrue(crater.get(i - 1).getY() >= crater.get(i).getY()); // top layer first
        }
    }

    @Test
    void refinedFindsUsesTheChancesItIsGiven() {
        ChanceSource hits = () -> 0.0;
        ChanceSource misses = () -> 0.999;
        assertEquals(Optional.of(TreasureTier.UNCOMMON),
                RefinedFinds.secondFind(TreasureTier.COMMON, 0.3, 1.0, hits)); // always upgrades
        assertEquals(Optional.empty(), RefinedFinds.secondFind(TreasureTier.COMMON, 0.3, 1.0, misses));
        assertEquals(Optional.of(TreasureTier.COMMON), RefinedFinds.secondFind(TreasureTier.COMMON, 1.0, 0, hits));
    }

    @Test
    void everyExcavationIdIsInTheTree() {
        for (String id : List.of(ExcavationNodes.TREASURE_SENSE, ExcavationNodes.KEEN_EYE,
                ExcavationNodes.ARCHAEOLOGIST, ExcavationNodes.GOLD_DIGGER, ExcavationNodes.HARDENED_SHOVELS,
                ExcavationNodes.POWER_DIG, ExcavationNodes.MOMENTUM, ExcavationNodes.GROUND_POUND,
                ExcavationNodes.RICH_SOIL, ExcavationNodes.GLASSBLOWER, ExcavationNodes.CLAY_COLLECTOR,
                ExcavationNodes.PATH_MAKER, ExcavationNodes.FOSSIL_HUNTER)) {
            assertTrue(SkillTrees.of(Skill.EXCAVATION).node(id).isPresent(), id);
        }
        for (String id : List.of(ExcavationNodes.DOWSING, ExcavationNodes.BURIED_RICHES, ExcavationNodes.WIDE_DIG)) {
            assertTrue(SkillTrees.EXCAVATION.capstones().stream().anyMatch(c -> c.id().equals(id)), id);
        }
    }
}
