package com.camperscrub.skillcraft.tree;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How the tree screen lays a skill tree out: one column per branch, in the order the branches
 * were declared, each listing its nodes top to bottom. Pure logic: no Minecraft classes.
 */
public final class TreeLayout {

    /** One branch's column. */
    public record Column(String branch, List<TreeNode> nodes) {
    }

    private TreeLayout() {
    }

    public static List<Column> columns(SkillTree tree) {
        Map<String, List<TreeNode>> byBranch = new LinkedHashMap<>();
        for (TreeNode node : tree.nodes()) {
            byBranch.computeIfAbsent(node.branch(), branch -> new ArrayList<>()).add(node);
        }
        List<Column> columns = new ArrayList<>();
        byBranch.forEach((branch, nodes) -> columns.add(new Column(branch, List.copyOf(nodes))));
        return columns;
    }

    /** The most nodes in any one column, for sizing the screen. */
    public static int tallest(List<Column> columns) {
        int tallest = 0;
        for (Column column : columns) {
            tallest = Math.max(tallest, column.nodes().size());
        }
        return tallest;
    }
}
