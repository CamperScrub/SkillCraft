package com.camperscrub.skillcraft.tree;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TreeLayoutTest {

    @Test
    void oneColumnPerBranchInOrder() {
        List<TreeLayout.Column> columns = TreeLayout.columns(SkillTrees.WOODCUTTING);
        assertEquals(List.of("lumberjack", "frenzy", "forester"), columns.stream().map(TreeLayout.Column::branch).toList());
        assertEquals("bountiful_logs", columns.getFirst().nodes().getFirst().id());
        assertEquals(7, TreeLayout.tallest(columns)); // Frenzy: 5 nodes and an either/or pair
    }
}
