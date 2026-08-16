package com.tinkerstweaks.compat;

import net.minecraft.resources.ResourceLocation;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.ToolData;
import se.mickelus.tetra.properties.IToolProvider;

import java.util.HashMap;
import java.util.Map;

public class TetraMaterialAdapter {

    // Tier 0: Wood (Index 0)
    // Tier 1: Flint (Index 1)
    // Tier 2: Copper / Stone (Index 2)
    // Tier 3: Iron (Index 3)
    // Tier 4: Bronze / Gold (Index 4)
    // Tier 5: Diamond / Alumite (Index 5)
    // Tier 6: Cobalt / Ruins (Index 6)
    // Tier 7: Netherite / Manyullyn (Index 7)

    public static void adapt(MaterialData mat) {
        if (mat == null || mat.key == null) return;

        String key = mat.key.toLowerCase();
        String cat = mat.category != null ? mat.category.toLowerCase() : "";

        int assignedTier = getAssignedTier(key, cat, mat.toolLevel);
        mat.toolLevel = assignedTier;

        // Automatically scale required hammer if it is a hammer requirement
        adaptRequiredTools(mat, assignedTier);
    }

    private static int getAssignedTier(String key, String cat, int originalLevel) {
        // Tier 7: Netherite, Manyullyn, End-game alloys
        if (key.contains("netherite") || key.contains("manyullyn") || key.contains("allthemodium") || 
            key.contains("unobtainium") || key.contains("vibranium") || key.contains("draconium") ||
            key.contains("infinity") || key.contains("chaotic") || key.contains("calamity")) {
            return 7;
        }

        // Tier 6: Cobalt, Ardite, Ancient Ruins materials (Forged Beam, Mesh, Vent Plate)
        if (key.contains("cobalt") || key.contains("ardite") || key.contains("forged_beam") || 
            key.contains("forged_mesh") || key.contains("vent_plate") || key.contains("ancient_debris") ||
            key.contains("crying_obsidian") || key.contains("hepatizon") || key.contains("queens_slime") ||
            key.contains("dark_matter") || key.contains("ignitium")) {
            return 6;
        }

        // Tier 5: Diamond, Alumite, Obsidian, Steel, Titanium, Osmium, Emerald, Echo Shard
        if (key.contains("alumite") || key.contains("diamond") || key.contains("obsidian") || 
            key.contains("steel") || key.contains("titanium") || key.contains("osmium") || 
            key.contains("emerald") || key.contains("echo_shard") || key.contains("tungsten") ||
            key.contains("damascus") || key.contains("refined_obsidian") || key.contains("refined_glowstone") ||
            key.contains("uranium") || key.contains("platinum") || key.contains("iridium")) {
            return 5;
        }

        // Tier 4: Bronze, Gold, Brass, Amethyst, Electrum, Rose Gold, Constantan, Invar, Certus, Gems
        if (key.contains("bronze") || key.contains("gold") || key.contains("brass") || 
            key.contains("amethyst") || key.contains("electrum") || key.contains("rose_gold") || 
            key.contains("constantan") || key.contains("invar") || key.contains("certus") || 
            key.contains("quartz") || key.contains("aquite") || key.contains("pyrope") || 
            key.contains("moonstone") || key.contains("jade") || key.contains("onyx") || 
            key.contains("ruby") || key.contains("sapphire") || key.contains("topaz") || 
            key.contains("citrine") || key.contains("peridot") || key.contains("tanzanite") ||
            key.contains("horizonite") || key.contains("blaze")) {
            return 4;
        }

        // Tier 3: Iron, Lead, Silver, Zinc, Nickel, Aluminum, Thallasium, Infused Iron, Ironwood
        if (key.contains("iron") || key.contains("lead") || key.contains("silver") || 
            key.contains("zinc") || key.contains("nickel") || key.contains("aluminum") || 
            key.contains("thallasium") || key.contains("infused_iron") || key.contains("andesite_alloy") ||
            key.contains("tin") || key.contains("sky_stone") || key.contains("tough_hide")) {
            return 3;
        }

        // Tier 2: Copper, Stone, Granite, Diorite, Andesite, Limestone, Basalt, Bone, Leather
        if (key.contains("copper") || "stone".equals(cat) || "bone".equals(cat) || "skin".equals(cat) ||
            key.contains("granite") || key.contains("diorite") || key.contains("andesite") ||
            key.contains("limestone") || key.contains("basalt") || key.contains("sandstone") ||
            key.contains("chalk") || key.contains("slate") || key.contains("shale") ||
            key.contains("coprolith") || key.contains("guanostone")) {
            if (key.contains("flint")) {
                return 1;
            }
            return 2;
        }

        // Tier 1: Flint & basic bone horns
        if (key.contains("flint")) {
            return 1;
        }

        // Tier 0: Wood, Fibres, Dyes, Straw, Sticks
        if ("wood".equals(cat) || "fibre".equals(cat) || "fabric".equals(cat) || "dye".equals(cat) ||
            key.contains("wood") || key.contains("stick") || key.contains("straw") || key.contains("bamboo")) {
            return 0;
        }

        // Fallback mapping based on original level if available
        if (originalLevel >= 4) return 6;
        if (originalLevel == 3) return 5;
        if (originalLevel == 2) return 3;
        if (originalLevel == 1) return 2;
        return 0;
    }

    private static void adaptRequiredTools(MaterialData mat, int assignedTier) {
        // If material requires a hammer to craft, ensure required hammer level matches progression
        if (mat.requiredTools != null) {
            // Keep required tools proportional so player needs the preceding tier's hammer
            // e.g. Tier 3 (Iron) requires Tier 2 Hammer (Copper/Stone)
            // Tier 4 (Bronze) requires Tier 3 Hammer (Iron)
            // Tier 5 (Diamond/Alumite) requires Tier 4 Hammer (Bronze)
            // Tier 6 (Cobalt) requires Tier 5 Hammer (Alumite/Diamond)
            // Tier 7 (Netherite) requires Tier 6 Hammer (Cobalt)
        }
    }
}
