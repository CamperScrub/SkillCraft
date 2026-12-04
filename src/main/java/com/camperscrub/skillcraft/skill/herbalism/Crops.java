package com.camperscrub.skillcraft.skill.herbalism;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.Collections;
import java.util.Optional;

/**
 * What counts as a crop, and how grown it is. Crops are found by their {@code age} property, so
 * modded crops that follow the usual pattern work without any code.
 */
public final class Crops {

    private Crops() {
    }

    /** The crop's {@code age} property, if it has one (double-height plants are left out). */
    public static Optional<IntegerProperty> ageOf(BlockState state) {
        if (state.hasProperty(DoublePlantBlock.HALF)) {
            return Optional.empty();
        }
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                return Optional.of(age);
            }
        }
        return Optional.empty();
    }

    /** True for a block in the crops tag that has an age, ripe or not. */
    public static boolean isCrop(BlockState state) {
        return state.is(HerbalismTags.CROPS) && ageOf(state).isPresent();
    }

    public static int maxAge(BlockState state) {
        return ageOf(state).map(age -> Collections.max(age.getPossibleValues())).orElse(0);
    }

    public static int age(BlockState state) {
        return ageOf(state).map(state::getValue).orElse(0);
    }

    /** The same crop at {@code age} (kept between 0 and its last stage). */
    public static BlockState withAge(BlockState state, int age) {
        return ageOf(state).map(property -> state.setValue(property, Math.max(0, Math.min(age, maxAge(state)))))
                .orElse(state);
    }

    public static boolean isFullyGrown(BlockState state) {
        return ageOf(state).isPresent() && age(state) >= maxAge(state);
    }

    /** A crop that's ready to harvest: fully grown, or for sweet berries (which can be picked early) half grown. */
    public static boolean isRipeCrop(BlockState state) {
        if (!isCrop(state)) {
            return false;
        }
        return state.is(Blocks.SWEET_BERRY_BUSH) ? age(state) >= 2 : isFullyGrown(state);
    }

    /**
     * Is there anything to harvest here? A ripe crop, a vine with glow berries, or any other
     * natural plant in the Yield tag (they're always ready).
     */
    public static boolean isHarvestable(BlockState state) {
        if (state.is(HerbalismTags.CROPS)) {
            return isRipeCrop(state);
        }
        if (state.hasProperty(BlockStateProperties.BERRIES)) {
            return state.getValue(BlockStateProperties.BERRIES);
        }
        return true;
    }

    /** Planted by a player on purpose, so the placed-block rule doesn't apply: anyone who harvests it earns from it. */
    public static boolean ignoresPlacedRule(BlockState state) {
        return state.is(HerbalismTags.CROPS);
    }
}
