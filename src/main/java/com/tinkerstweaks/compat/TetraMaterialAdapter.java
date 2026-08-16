package com.tinkerstweaks.compat;

import net.minecraftforge.common.ToolAction;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.ToolData;

import java.util.Map;

public class TetraMaterialAdapter {

    /**
     * Automatic mathematical Tier-to-Tier bridge from old 5-level scale to Iguana 8-tier ladder.
     * 
     * Old Scale:
     * 0: Wood
     * 1: Stone / Gold
     * 2: Iron
     * 3: Diamond
     * 4: Netherite
     * 
     * Iguana 8-Tier Ladder:
     * 0: minecraft:wood (Wood)
     * 1: tinkerstweaks:flint (Flint)
     * 2: minecraft:stone (Copper / Stone)
     * 3: minecraft:iron (Iron)
     * 4: tinkerstweaks:tin (Bronze)
     * 5: minecraft:diamond (Alumite / Diamond)
     * 6: tinkerstweaks:cobalt (Cobalt)
     * 7: minecraft:netherite (Netherite)
     */
    public static void adapt(MaterialData mat) {
        if (mat == null) return;

        // 1. Map toolLevel automatically by tier index
        mat.toolLevel = mapTierIndex(mat.toolLevel, mat.key);

        // 2. Map required tool levels (e.g. required hammer level) automatically
        if (mat.requiredTools != null) {
            adaptToolData(mat.requiredTools);
        }
    }

    public static int mapTierIndex(int oldTier, String key) {
        // Special case: Flint is strictly Tier 1 in Iguana progression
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
            for (Map.Entry<ToolAction, Float> entry : toolData.levelMap.entrySet()) {
                if (entry.getValue() != null) {
                    int oldLevel = Math.round(entry.getValue());
                    entry.setValue((float) mapTierIndex(oldLevel, null));
                }
            }
        }
    }
}
