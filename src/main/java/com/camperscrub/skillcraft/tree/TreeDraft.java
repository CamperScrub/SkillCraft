package com.camperscrub.skillcraft.tree;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ranks lined up on the tree screen but not yet confirmed. Clicking a node adds a rank here,
 * right-clicking takes one back off, and nothing reaches the server until the player confirms.
 * Every rank is checked against the tree's rules as if the earlier ones were already bought, so
 * what's confirmed is always something the server will accept. Pure logic: no Minecraft classes.
 */
public final class TreeDraft {

    private final SkillTree tree;
    private final TreeRules rules;
    private final List<String> pending = new ArrayList<>(); // in the order they were picked

    public TreeDraft(SkillTree tree, TreeRules rules) {
        this.tree = tree;
        this.rules = rules;
    }

    /** The owned ranks with the pending ones added on top. */
    public Map<String, Integer> ranks(Map<String, Integer> owned) {
        Map<String, Integer> ranks = new HashMap<>(owned);
        for (String id : pending) {
            ranks.merge(id, 1, Integer::sum);
        }
        return ranks;
    }

    /** How many unconfirmed ranks {@code nodeId} has. */
    public int pending(String nodeId) {
        int count = 0;
        for (String id : pending) {
            if (id.equals(nodeId)) {
                count++;
            }
        }
        return count;
    }

    public List<String> pending() {
        return List.copyOf(pending);
    }

    public boolean isEmpty() {
        return pending.isEmpty();
    }

    /** Lines up one more rank of {@code nodeId}, if the rules allow it on top of what's pending. */
    public BuyResult add(String nodeId, Map<String, Integer> owned, int level) {
        BuyResult result = rules.check(tree, ranks(owned), level, nodeId);
        if (result.ok()) {
            pending.add(nodeId);
        }
        return result;
    }

    /**
     * Takes back the last pending rank of {@code nodeId}. Refused (false) if it has none, or if a
     * pending rank further down the branch needs it.
     */
    public boolean remove(String nodeId, Map<String, Integer> owned, int level) {
        int index = pending.lastIndexOf(nodeId);
        if (index < 0) {
            return false;
        }
        List<String> without = new ArrayList<>(pending);
        without.remove(index);
        if (!valid(without, owned, level)) {
            return false;
        }
        pending.remove(index);
        return true;
    }

    /** Drops everything if the owned ranks changed under it (a respec, a level loss) so it no longer fits. */
    public void revalidate(Map<String, Integer> owned, int level) {
        if (!valid(pending, owned, level)) {
            pending.clear();
        }
    }

    public void clear() {
        pending.clear();
    }

    private boolean valid(List<String> ids, Map<String, Integer> owned, int level) {
        Map<String, Integer> ranks = new HashMap<>(owned);
        for (String id : ids) {
            if (!rules.check(tree, ranks, level, id).ok()) {
                return false;
            }
            ranks.merge(id, 1, Integer::sum);
        }
        return true;
    }
}
