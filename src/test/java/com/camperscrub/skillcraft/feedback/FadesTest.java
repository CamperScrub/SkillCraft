package com.camperscrub.skillcraft.feedback;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FadesTest {

    private static final float DELTA = 1e-4f;

    /** Fades in over 300 ms and out over 500 ms, like Ore Sense. */
    private static Fades<String> fades() {
        return new Fades<>(300, 500);
    }

    @Test
    void somethingNewFadesIn() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        assertEquals(0f, fades.alpha("diamond", 1000), DELTA);
        assertEquals(0.5f, fades.alpha("diamond", 1150), DELTA);
        assertEquals(1f, fades.alpha("diamond", 1300), DELTA);
        assertEquals(1f, fades.alpha("diamond", 5000), DELTA, "and stays fully visible");
    }

    @Test
    void stayingPresentDoesntRestartTheFade() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        fades.update(Set.of("diamond"), 1150);
        assertEquals(1f, fades.alpha("diamond", 1300), DELTA);
    }

    @Test
    void somethingGoneFadesOut() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        fades.update(Set.of(), 2000); // fully visible by now
        assertEquals(1f, fades.alpha("diamond", 2000), DELTA);
        assertEquals(0.5f, fades.alpha("diamond", 2250), DELTA);
        assertEquals(0f, fades.alpha("diamond", 2500), DELTA);
    }

    @Test
    void goingHalfwayInThenOutFadesFromHalfway() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        fades.update(Set.of(), 1150); // only half in
        assertEquals(0.5f, fades.alpha("diamond", 1150), DELTA, "no jump");
        assertEquals(0.25f, fades.alpha("diamond", 1275), DELTA);
        assertEquals(0f, fades.alpha("diamond", 1400), DELTA);
    }

    @Test
    void comingBackWhileFadingOutFadesBackInFromThere() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        fades.update(Set.of(), 2000);
        fades.update(Set.of("diamond"), 2250); // half faded out
        assertEquals(0.5f, fades.alpha("diamond", 2250), DELTA);
        assertEquals(1f, fades.alpha("diamond", 2400), DELTA);
    }

    @Test
    void visibleListsEverythingStillOnScreen() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond", "iron"), 1000);
        fades.update(Set.of("iron"), 2000);
        Map<String, Float> visible = fades.visible(2250);
        assertEquals(0.5f, visible.get("diamond"), DELTA, "still fading out");
        assertEquals(1f, visible.get("iron"), DELTA);
    }

    @Test
    void finishedFadeOutsAreForgotten() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        fades.update(Set.of(), 2000);
        assertTrue(fades.visible(3000).isEmpty());
        assertEquals(0f, fades.alpha("diamond", 3000), DELTA);
        fades.update(Set.of("diamond"), 3000);
        assertEquals(0f, fades.alpha("diamond", 3000), DELTA, "a fresh fade-in, not a jump back to full");
    }

    @Test
    void clearForgetsEverythingAtOnce() {
        Fades<String> fades = fades();
        fades.update(Set.of("diamond"), 1000);
        fades.clear();
        assertTrue(fades.visible(1300).isEmpty());
    }
}
