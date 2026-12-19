package com.tinkerstweaks.compat;

import net.neoforged.neoforge.common.ItemAbility;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.ToolData;

import java.util.Map;

public class TetraMaterialAdapter {

    /**
     * Aligns Tetra material toolLevel with the 8-tier Iguana ladder without double-shifting.
     *
     * In Tetra 1.20.1, MaterialData.Deserializer already resolves string toolLevels (e.g.
     * "minecraft:stone", "minecraft:iron", "tinkerstweaks:tin") via TierSortingRegistry and
     * stores them as 1-based indices into TierHelper.tiers (wood=1, flint=2, stone=3, iron=4,
     * tin=5, diamond=6, cobalt=7, netherite=8). ItemModularHandheld.getHarvestTier then converts
     * back to the 0-based TierHelper index with (toolLevel - 1).
     *
     * Remapping those already-resolved values through the legacy 5-tier scale caused copper/iron/gold
     * to jump to Alumite/Netherite. We only ensure any "flint" material maps to Tier 1 (toolLevel=2).
     */
    public static void adapt(MaterialData mat) {
        if (mat == null) return;

        if (mat.key != null && mat.key.toLowerCase().contains("flint") && mat.toolLevel > 0) {
            mat.toolLevel = 2; // 1-based toolLevel -> getHarvestTier() returns 1 (tinkerstweaks:flint)
        }
    }

    public static int mapTierIndex(int oldTier, String key) {
        // Legacy helper kept for compatibility: maps 0-based old 5-tier indices to 0-based 8-tier indices
        if (key != null && key.toLowerCase().contains("flint")) {
            return 1;
        }

        return switch (oldTier) {
            case 0 -> 0; // Wood -> Tier 0
            case 1 -> 2; // Stone/Gold -> Tier 2 (Copper/Stone)
            case 2 -> 3; // Iron -> Tier 3 (Iron)
            case 3 -> 5; // Diamond -> Tier 5 (Alumite/Diamond)
            case 4 -> 7; // Netherite -> Tier 7 (Netherite)
            default -> {
                if (oldTier >= 5) yield 7;
                if (oldTier < 0) yield oldTier;
                yield oldTier;
            }
        };
    }

    private static void adaptToolData(ToolData toolData) {
        if (toolData.levelMap != null) {
            for (Map.Entry<ItemAbility, Float> entry : toolData.levelMap.entrySet()) {
                if (entry.getValue() != null) {
                    int oldLevel = Math.round(entry.getValue());
                    entry.setValue((float) mapTierIndex(oldLevel, null));
                }
            }
        }
    }
}
