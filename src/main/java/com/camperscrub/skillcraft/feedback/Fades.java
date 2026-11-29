package com.camperscrub.skillcraft.feedback;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Fades things in when they appear and out when they go, by a time in milliseconds. Pure logic:
 * {@code T} is a block position in game and a String in the tests.
 *
 * <p>Each fade remembers which way it's going, the alpha it started from and when it started, so
 * a change of direction halfway carries on from where it was instead of jumping.
 */
public final class Fades<T> {

    /** Fading {@code in} or out, starting from alpha {@code from} at time {@code since}. */
    private record Fade(boolean in, float from, long since) {
    }

    private final long fadeInMillis;
    private final long fadeOutMillis;
    private final Map<T, Fade> fades = new HashMap<>();

    public Fades(long fadeInMillis, long fadeOutMillis) {
        this.fadeInMillis = fadeInMillis;
        this.fadeOutMillis = fadeOutMillis;
    }

    /**
     * What's there now. Anything new starts fading in from 0; anything fading out that's back
     * fades in from where it was; anything that's gone starts fading out from where it was.
     */
    public void update(Set<T> present, long now) {
        for (T key : present) {
            Fade fade = fades.get(key);
            if (fade == null) {
                fades.put(key, new Fade(true, 0, now));
            } else if (!fade.in()) {
                fades.put(key, new Fade(true, alpha(key, now), now));
            }
        }
        for (Map.Entry<T, Fade> entry : fades.entrySet()) {
            if (entry.getValue().in() && !present.contains(entry.getKey())) {
                entry.setValue(new Fade(false, alpha(entry.getKey(), now), now));
            }
        }
    }

    /**
     * How visible {@code key} is at {@code now}, from 0 to 1. Not known: 0.
     * <ul>
     *   <li>Fading in: {@code from} plus the time since it started, as a share of
     *       {@code fadeInMillis}, but never above 1.</li>
     *   <li>Fading out: {@code from} minus the time since it started, as a share of
     *       {@code fadeOutMillis}, but never below 0.</li>
     * </ul>
     */
    public float alpha(T key, long now) {
        Fade fade = fades.get(key);
        if (fade == null) {
            return 0;                                              // unknown: invisible
        }
        long elapsed = now - fade.since();                         // ms since this fade started

        if (fade.in()) {
            float alpha = fade.from() + (float) elapsed / fadeInMillis;
            return Math.min(1, alpha);                             // stop at fully visible
        }
        float alpha = fade.from() - (float) elapsed / fadeOutMillis;
        return Math.max(0, alpha);                                 // stop at invisible
    }
    /** Everything still on screen at {@code now}, with its alpha. Finished fade-outs are forgotten. */
    public Map<T, Float> visible(long now) {
        Map<T, Float> visible = new HashMap<>();
        Iterator<Map.Entry<T, Fade>> iterator = fades.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<T, Fade> entry = iterator.next();
            float alpha = alpha(entry.getKey(), now);
            if (alpha > 0) {
                visible.put(entry.getKey(), alpha);
            } else if (!entry.getValue().in()) {
                iterator.remove();
            }
        }
        return visible;
    }

    /** Forgets everything at once, for leaving a world. */
    public void clear() {
        fades.clear();
    }
}
