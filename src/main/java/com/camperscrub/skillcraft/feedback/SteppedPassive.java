package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.skill.Skill;

import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;

/**
 * A passive that unlocks at a level and then improves in steps, such as Lucky Strike or Stab,
 * described for its action bar messages. Pure logic: no Minecraft classes.
 *
 * <p>Messages use the keys {@code skillcraft.unlock.<id>} and {@code skillcraft.improved.<id>};
 * {@code improvement} gives the improved message's arguments at the new level ("1.5%", "20").
 */
public record SteppedPassive(Skill skill, String id, LevelCheck unlocked, LevelCheck improved,
                             IntFunction<List<Object>> improvement) {

    /** Did something happen on a level-up from {@code oldLevel} to {@code newLevel}? */
    @FunctionalInterface
    public interface LevelCheck {
        boolean between(int oldLevel, int newLevel);
    }

    /** A translation key and its arguments. */
    public record Message(String key, List<Object> args) {
    }

    /**
     * The message for a level-up, if there is one: the unlock message, or else the improved
     * message with the new level's numbers. Unlocking is checked first, so a jump that crosses
     * both (350 to 550) only shows the unlock.
     */
    public Optional<Message> messageFor(int oldLevel, int newLevel) {
        if (unlocked.between(oldLevel, newLevel)) {
            return Optional.of(new Message("skillcraft.unlock." + id, List.of()));
        }
        if (improved.between(oldLevel, newLevel)) {
            return Optional.of(new Message("skillcraft.improved." + id, improvement.apply(newLevel)));
        }
        return Optional.empty();
    }
}
