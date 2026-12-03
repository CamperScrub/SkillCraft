package com.camperscrub.skillcraft.feedback;

import com.camperscrub.skillcraft.config.Config;
import com.camperscrub.skillcraft.skill.Skill;
import com.camperscrub.skillcraft.skill.excavation.ExcavationNodes;
import com.camperscrub.skillcraft.skill.mining.MiningNodes;
import com.camperscrub.skillcraft.skill.swordsmanship.SwordsmanshipNodes;
import com.camperscrub.skillcraft.skill.woodcutting.WoodcuttingNodes;
import com.camperscrub.skillcraft.tree.Capstone;
import com.camperscrub.skillcraft.tree.SkillTree;
import com.camperscrub.skillcraft.tree.SkillTrees;
import com.camperscrub.skillcraft.tree.TreeNode;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DescriptionsTest {

    private static final Path LANG = Path.of("src/main/resources/assets/skillcraft/lang/en_us.json");
    private static final Pattern PLACEHOLDER = Pattern.compile("%s");

    @AfterEach
    void backToDefaults() {
        Config.reset();
    }

    @Test
    void defaultsReadLikeTheDesignDoc() {
        assertArrayEquals(new Object[]{"5%", "3×"}, Descriptions.node(MiningNodes.JACKPOT));
        assertArrayEquals(new Object[]{4, "20", 60}, Descriptions.node(MiningNodes.DETONATE));
        assertArrayEquals(new Object[]{"0.25", "10"}, Descriptions.node(WoodcuttingNodes.MOMENTUM));
        assertArrayEquals(new Object[]{"0", "25%"}, Descriptions.node(MiningNodes.DEEP_DWELLER));
        assertArrayEquals(new Object[]{"50%"}, Descriptions.node(ExcavationNodes.MASTERY));
        assertArrayEquals(new Object[]{"third", "2"}, Descriptions.node(SwordsmanshipNodes.BLADE_DANCER));
        assertArrayEquals(new Object[]{"2"}, Descriptions.ability("giga_drill_breaker"));
    }

    @Test
    void followTheConfig() {
        Config.apply("{\"mining\": {\"detonateRadius\": 6}, \"abilities\": {\"quickRecoveryPerRank\": 0.05}}");
        assertEquals(6, Descriptions.node(MiningNodes.DETONATE)[0]);
        assertEquals("5%", Descriptions.node(WoodcuttingNodes.QUICK_RECOVERY)[0]);
    }

    /** Every description gets exactly as many numbers as it has places for them. */
    @Test
    void argumentsMatchTheLanguageFile() throws IOException {
        Assumptions.assumeTrue(Files.exists(LANG), "language file not found from here");
        JsonObject lang = JsonParser.parseString(Files.readString(LANG)).getAsJsonObject();
        List<String> wrong = new ArrayList<>();
        for (Skill skill : Skill.values()) {
            SkillTree tree = SkillTrees.of(skill);
            List<String> ids = new ArrayList<>();
            tree.nodes().stream().map(TreeNode::id).forEach(ids::add);
            tree.capstones().stream().map(Capstone::id).forEach(ids::add);
            for (String id : ids) {
                String key = tree.translationKey(id) + ".desc";
                assertTrue(lang.has(key), key);
                int places = count(lang.get(key).getAsString());
                int given = Descriptions.node(tree.ref(id)).length;
                if (places != given) {
                    wrong.add(key + ": " + places + " places, " + given + " numbers");
                }
            }
        }
        for (String ability : List.of("super_breaker", "lumber_frenzy", "giga_drill_breaker", "serrated_strikes")) {
            String key = "skillcraft.screen.overview.ability_desc." + ability;
            if (count(lang.get(key).getAsString()) != Descriptions.ability(ability).length) {
                wrong.add(key);
            }
        }
        assertEquals(List.of(), wrong);
    }

    private static int count(String text) {
        Matcher m = PLACEHOLDER.matcher(text);
        int n = 0;
        while (m.find()) {
            n++;
        }
        return n;
    }
}
