package com.camperscrub.skillcraft.tree;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TreeDraftTest {

    private final TreeRules rules = new TreeRules(new SkillPointRules());
    private final SkillTree mining = SkillTrees.MINING;

    @Test
    void pendingRanksStackOnOwnedOnes() {
        TreeDraft draft = new TreeDraft(mining, rules);
        Map<String, Integer> owned = Map.of("wider_reach", 1, "rich_veins", 1);
        assertEquals(BuyResult.OK, draft.add("rich_veins", owned, 100));
        assertEquals(BuyResult.OK, draft.add("rich_veins", owned, 100));
        assertEquals(3, draft.ranks(owned).get("rich_veins"));
        assertEquals(2, draft.pending("rich_veins"));
    }

    @Test
    void cantLineUpMoreThanThePointsAllow() {
        TreeDraft draft = new TreeDraft(mining, rules);
        Map<String, Integer> owned = Map.of("wider_reach", 1);                   // 1 point spent
        assertEquals(BuyResult.OK, draft.add("rich_veins", owned, 50));
        assertEquals(BuyResult.OK, draft.add("rich_veins", owned, 50));
        assertEquals(BuyResult.NOT_ENOUGH_POINTS, draft.add("rich_veins", owned, 50));
        assertEquals(List.of("rich_veins", "rich_veins"), draft.pending());
    }

    @Test
    void cantTakeBackARankSomethingPendingNeeds() {
        TreeDraft draft = new TreeDraft(mining, rules);
        draft.add("wider_reach", Map.of(), 1000);
        draft.add("rich_veins", Map.of(), 1000);
        draft.add("gem_sense", Map.of(), 1000);
        assertFalse(draft.remove("rich_veins", Map.of(), 1000)); // Gem Sense needs it
        assertTrue(draft.remove("gem_sense", Map.of(), 1000));
        assertTrue(draft.remove("rich_veins", Map.of(), 1000));
        assertFalse(draft.remove("wider_reach", Map.of(), 1000) && !draft.isEmpty(), "Rich Veins is gone, so the first node can go");
        assertTrue(draft.isEmpty());
        assertFalse(draft.remove("rich_veins", Map.of(), 1000)); // nothing pending to take back
    }

    @Test
    void ownedRanksCantBeTakenBack() {
        TreeDraft draft = new TreeDraft(mining, rules);
        assertFalse(draft.remove("rich_veins", Map.of("rich_veins", 2), 1000));
    }

    @Test
    void aRespecUnderneathClearsTheDraft() {
        TreeDraft draft = new TreeDraft(mining, rules);
        draft.add("gem_sense", Map.of("rich_veins", 1), 1000);
        draft.revalidate(Map.of(), 1000); // Rich Veins was refunded
        assertTrue(draft.isEmpty());
    }
}
