package org.Pursar.easyOre.listener;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.*;

public class PlayerListener implements Listener {

    private static final Set<Set<Material>> ORE = Set.of(
            Set.of(Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE),
            Set.of(Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE),
            Set.of(Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE),
            Set.of(Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE),
            Set.of(Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE),
            Set.of(Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE),
            Set.of(Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE),
            Set.of(Material.NETHER_GOLD_ORE),
            Set.of(Material.NETHER_QUARTZ_ORE)
    );

    private static final Set<Material> PICKAXE = Set.of(
            Material.WOODEN_PICKAXE, Material.STONE_PICKAXE, Material.IRON_PICKAXE,
            Material.GOLDEN_PICKAXE, Material.DIAMOND_PICKAXE, Material.NETHERITE_PICKAXE
    );

    private static final int MAX = 50;

    public PlayerListener() {
    }

    @EventHandler(ignoreCancelled = true)
    private void onBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (!player.isSneaking()) {
            return;
        }

        if (!PICKAXE.contains(player.getInventory().getItemInMainHand().getType())) {
            return;
        }

        if (!player.hasPermission("easyore.use")) {
            return;
        }

        Block start = event.getBlock();
        Set<Material> group = getGroup(start.getType());
        if (group == null) {
            return;
        }

        vein(player, start, group);
    }

    private void vein(Player player, Block start, Set<Material> group) {
        Queue<Block> queue = new LinkedList<>();
        Set<Block> visited = new HashSet<>();

        queue.add(start);

        while (!queue.isEmpty()) {
            Block block = queue.poll();
            if (block == null || visited.contains(block)) {
                continue;
            }

            if (!group.contains(block.getType())) {
                continue;
            }

            visited.add(block);

            if (visited.size() > MAX) {
                break;
            }

            block.breakNaturally(player.getInventory().getItemInMainHand());

            for (BlockFace face : BlockFace.values()) {
                if (!face.isCartesian()) {
                    continue;
                }

                Block relative = block.getRelative(face);
                if (!visited.contains(relative) && group.contains(relative.getType())) {
                    queue.add(relative);
                }
            }
        }
    }

    private Set<Material> getGroup(Material mat) {
        for (Set<Material> group : ORE) {
            if (group.contains(mat)) {
                return group;
            }
        }

        return null;
    }
}
