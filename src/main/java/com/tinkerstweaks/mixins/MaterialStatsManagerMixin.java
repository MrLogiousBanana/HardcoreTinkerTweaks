package com.tinkerstweaks.mixins;

import com.google.gson.JsonObject;
import com.tinkerstweaks.HeadStatsConfig;
import com.tinkerstweaks.MaterialConstants;
import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsManager;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = MaterialStatsManager.class, remap = false)
public class MaterialStatsManagerMixin {

    /**
     * Curated Presets for Popular Modded and Vanilla Materials.
     * Maps material path to its base mining tier (with the -1 penalty).
     * Leveling adds +1 to reach the target tier.
     */
    private static final Map<String, String> PRESET_TIERS = new HashMap<>();
    private static final Map<String, HeadStatsConfig> STAT_OVERRIDES = new HashMap<>();

    static {
        // --- Tier 0: Flint Level (Base: wood -> Honed: flint) ---
        PRESET_TIERS.put("flint", "minecraft:wood");
        STAT_OVERRIDES.put("flint", new HeadStatsConfig(60, 2.5, null));

        // --- Tier 1: Copper Level (Base penalty -1 -> flint; Honed -> stone/Copper) ---
        PRESET_TIERS.put("copper", "tinkerstweaks:flint");
        STAT_OVERRIDES.put("copper", new HeadStatsConfig(100, 3.5, 1.0));

        PRESET_TIERS.put("lead", "tinkerstweaks:flint");
        STAT_OVERRIDES.put("lead", new HeadStatsConfig(200, 2.7, null));

        PRESET_TIERS.put("rock", "tinkerstweaks:flint");
        STAT_OVERRIDES.put("rock", new HeadStatsConfig(130, 4.0, 1.0));

        PRESET_TIERS.put("rose_gold", "tinkerstweaks:flint");
        STAT_OVERRIDES.put("rose_gold", new HeadStatsConfig(100, null, null));

        PRESET_TIERS.put("andesite_alloy", "tinkerstweaks:flint");
        STAT_OVERRIDES.put("andesite_alloy", new HeadStatsConfig(170, 4.0, null));

        PRESET_TIERS.put("golden_amber", "tinkerstweaks:flint");
        PRESET_TIERS.put("cloggrum", "tinkerstweaks:flint");
        PRESET_TIERS.put("duralumin", "tinkerstweaks:flint");

        // --- Tier 2: Iron Level (Base penalty -1 -> stone; Honed -> iron) ---
        PRESET_TIERS.put("iron", "minecraft:stone");
        STAT_OVERRIDES.put("iron", new HeadStatsConfig(null, 4.5, null));

        PRESET_TIERS.put("silver", "minecraft:stone");
        STAT_OVERRIDES.put("silver", new HeadStatsConfig(200, 4.7, null));

        PRESET_TIERS.put("steeleaf", "minecraft:stone");
        PRESET_TIERS.put("ironwood", "minecraft:stone");

        PRESET_TIERS.put("pewter", "minecraft:stone");
        STAT_OVERRIDES.put("pewter", new HeadStatsConfig(null, 4.0, null));

        PRESET_TIERS.put("pig_iron", "minecraft:stone");
        STAT_OVERRIDES.put("pig_iron", new HeadStatsConfig(350, 5.0, null));

        PRESET_TIERS.put("constantan", "minecraft:stone");
        PRESET_TIERS.put("slimesteel", "minecraft:stone");
        PRESET_TIERS.put("manasteel", "minecraft:stone");
        PRESET_TIERS.put("brass", "minecraft:stone");
        PRESET_TIERS.put("zinc", "minecraft:stone");
        PRESET_TIERS.put("zanite", "minecraft:stone");
        PRESET_TIERS.put("froststeel", "minecraft:stone");
        PRESET_TIERS.put("pink_slime", "minecraft:stone");
        PRESET_TIERS.put("blazing_copper", "minecraft:stone");
        PRESET_TIERS.put("kepu", "minecraft:stone");
        PRESET_TIERS.put("chorus_metal", "minecraft:stone");
        PRESET_TIERS.put("aluminum", "minecraft:stone");
        PRESET_TIERS.put("slimebronze", "minecraft:stone");
        PRESET_TIERS.put("hematite", "minecraft:stone");

        // --- Tier 3: Bronze Level (Base penalty -1 -> iron; Honed -> tin/Bronze) ---
        PRESET_TIERS.put("thaumium", "minecraft:iron");
        PRESET_TIERS.put("compressed_iron", "minecraft:iron");
        PRESET_TIERS.put("bronze", "minecraft:iron");
        STAT_OVERRIDES.put("bronze", new HeadStatsConfig(630, 5.0, null));

        PRESET_TIERS.put("amethyst_bronze", "minecraft:iron");
        STAT_OVERRIDES.put("amethyst_bronze", new HeadStatsConfig(null, 6.0, null));

        PRESET_TIERS.put("electrum", "minecraft:iron");
        STAT_OVERRIDES.put("electrum", new HeadStatsConfig(null, 7.0, null));

        PRESET_TIERS.put("osmium", "minecraft:iron");
        PRESET_TIERS.put("knightmetal", "minecraft:iron");

        PRESET_TIERS.put("invar", "minecraft:iron");
        STAT_OVERRIDES.put("invar", new HeadStatsConfig(520, null, null));

        PRESET_TIERS.put("elementium", "minecraft:iron");
        PRESET_TIERS.put("source_gem", "minecraft:iron");
        PRESET_TIERS.put("utherium", "minecraft:iron");
        PRESET_TIERS.put("psimetal", "minecraft:iron");
        PRESET_TIERS.put("lavium", "minecraft:iron");
        PRESET_TIERS.put("qivium", "minecraft:iron");
        PRESET_TIERS.put("desh", "minecraft:iron");
        PRESET_TIERS.put("arcane_gold", "minecraft:iron");
        PRESET_TIERS.put("deorum", "minecraft:iron");
        PRESET_TIERS.put("astatine", "minecraft:iron");
        PRESET_TIERS.put("barium", "minecraft:iron");
        PRESET_TIERS.put("graphite", "minecraft:iron");
        PRESET_TIERS.put("yttrium", "minecraft:iron");

        // --- Tier 4: Alumite Level (Base penalty -1 -> tin; Honed -> diamond/Alumite) ---
        PRESET_TIERS.put("nicrosil", "tinkerstweaks:tin");
        PRESET_TIERS.put("soul_stained_steel", "tinkerstweaks:tin");
        PRESET_TIERS.put("alumite", "tinkerstweaks:tin");
        STAT_OVERRIDES.put("alumite", new HeadStatsConfig(1000, 7.0, 3.0));

        PRESET_TIERS.put("steel", "tinkerstweaks:tin");
        STAT_OVERRIDES.put("steel", new HeadStatsConfig(1200, null, null));

        PRESET_TIERS.put("fiery", "tinkerstweaks:tin");
        PRESET_TIERS.put("necronium", "tinkerstweaks:tin");
        PRESET_TIERS.put("terrasteel", "tinkerstweaks:tin");
        PRESET_TIERS.put("gravitite", "tinkerstweaks:tin");
        PRESET_TIERS.put("forgotten_metal", "tinkerstweaks:tin");
        PRESET_TIERS.put("forgotten", "tinkerstweaks:tin");
        PRESET_TIERS.put("refined_obsidian", "tinkerstweaks:tin");
        PRESET_TIERS.put("refined_glowstone", "tinkerstweaks:tin");
        PRESET_TIERS.put("neptunium", "tinkerstweaks:tin");
        PRESET_TIERS.put("ebony_psimetal", "tinkerstweaks:tin");
        PRESET_TIERS.put("ivory_psimetal", "tinkerstweaks:tin");
        PRESET_TIERS.put("durasteel", "tinkerstweaks:tin");
        PRESET_TIERS.put("ostrum", "tinkerstweaks:tin");
        PRESET_TIERS.put("calorite", "tinkerstweaks:tin");

        // --- Tier 5: Cobalt Level (Base penalty -1 -> diamond; Honed -> cobalt) ---
        PRESET_TIERS.put("knightslime", "minecraft:diamond");
        PRESET_TIERS.put("void_metal", "minecraft:diamond");
        PRESET_TIERS.put("cobalt", "minecraft:diamond");
        PRESET_TIERS.put("hepatizon", "minecraft:diamond");
        PRESET_TIERS.put("draconium", "minecraft:diamond");
        PRESET_TIERS.put("ignitium", "minecraft:diamond");
        PRESET_TIERS.put("epidote", "minecraft:diamond");
        PRESET_TIERS.put("beryllium", "minecraft:diamond");
        PRESET_TIERS.put("tellurium", "minecraft:diamond");
        PRESET_TIERS.put("actinium", "minecraft:diamond");

        // --- Tier 6: Netherite Level (Base penalty -1 -> cobalt; Honed -> netherite) ---
        PRESET_TIERS.put("malignant_pewter", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("manyullyn", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("ancient", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("cinderslime", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("queens_slime", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("awakened_draconium", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("neutronium", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("enderium", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("berkelium", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("germanium", "tinkerstweaks:cobalt");
        PRESET_TIERS.put("thallium", "tinkerstweaks:cobalt");
    }

    @Inject(method = "finishLoad", at = @At("HEAD"))
    private void onFinishLoad(Map<ResourceLocation, ?> rawMap, ResourceManager manager, CallbackInfo ci) {
        if (rawMap == null) return;

        for (Map.Entry<ResourceLocation, ?> entry : rawMap.entrySet()) {
            ResourceLocation materialId = entry.getKey();
            Object value = entry.getValue();
            if (!(value instanceof Map<?, ?> statsMap)) {
                continue;
            }

            String path = materialId.getPath().toLowerCase();

            // 0. Strip all stats from banned materials (keep material ID present for tags/redirects)
            if (MaterialConstants.BANNED_MATERIALS.contains(path)) {
                statsMap.clear();
                continue;
            }

            // 1. Enforce Handle-Only for organic/wood/bone/rock materials (remove tconstruct:head)
            if (MaterialConstants.isHandleOnly(path)) {
                removeStat(statsMap, "tconstruct:head");
            }

            // 2. Remap Head Mining Tier and Stat Overrides
            Object headObj = getStat(statsMap, "tconstruct:head");
            if (headObj instanceof JsonObject head) {
                // Apply custom stats overrides (durability, mining speed, melee attack)
                if (STAT_OVERRIDES.containsKey(path)) {
                    HeadStatsConfig cfg = STAT_OVERRIDES.get(path);
                    if (cfg.durability != null) head.addProperty("durability", cfg.durability);
                    if (cfg.miningSpeed != null) head.addProperty("mining_speed", cfg.miningSpeed);
                    if (cfg.meleeAttack != null) head.addProperty("melee_attack", cfg.meleeAttack);
                }

                if (head.has("mining_tier")) {
                    String currentTier = head.get("mining_tier").getAsString();
                    String targetTier = null;

                    // First: Check explicit curated presets
                    if (PRESET_TIERS.containsKey(path)) {
                        targetTier = PRESET_TIERS.get(path);
                    } else {
                        // Fallback: Dynamic remap based on vanilla mining tier (with -1 penalty)
                        switch (currentTier) {
                            case "minecraft:wood":
                                targetTier = "minecraft:wood";
                                break;
                            case "minecraft:gold":
                            case "minecraft:stone":
                                targetTier = "tinkerstweaks:flint";
                                break;
                            case "minecraft:iron":
                                targetTier = "minecraft:stone";
                                break;
                            case "minecraft:diamond":
                                targetTier = "minecraft:iron";
                                break;
                            case "minecraft:netherite":
                                targetTier = "tinkerstweaks:cobalt";
                                break;
                            default:
                                targetTier = "minecraft:stone";
                                break;
                        }
                    }

                    if (targetTier != null && !targetTier.equals(currentTier)) {
                        head.addProperty("mining_tier", targetTier);
                        TetraTinkersTweaks.LOGGER.info("Applied mining tier mapping for '{}': {} -> {}", materialId, currentTier, targetTier);
                    }
                }
            }

            // 3. Enforce flexible-only bindings and ensure allowed bindings (slimeskin, ichorskin, etc.) have binding stat
            if (MaterialConstants.isAllowedBinding(path)) {
                putStatIfAbsent(statsMap, "tconstruct:binding", new JsonObject());
            } else {
                removeStat(statsMap, "tconstruct:binding");
            }

            // 4. Only strip tconstruct:handle from rock/stone/flint materials so metals can still cast tough_handle
            //    (basic tool_handle is blocked for metals via PartRecipeMixin, MaterialCastingRecipeMixin, and disabled cast recipes)
            if (path.equals("rock") || path.contains("flint") || path.contains("stone")) {
                removeStat(statsMap, "tconstruct:handle");
            }

            // 5. Ensure bamboo has handle stats (vanilla TC3 bamboo only defines limb/grip/arrow_shaft)
            if (path.equals("bamboo")) {
                JsonObject bambooHandle = new JsonObject();
                bambooHandle.addProperty("durability", -0.05);
                bambooHandle.addProperty("mining_speed", 0.05);
                bambooHandle.addProperty("melee_speed", 0.1);
                bambooHandle.addProperty("melee_damage", 0.0);
                putStatIfAbsent(statsMap, "tconstruct:handle", bambooHandle);
            }

            // 6. Ensure manastring has bowstring stats
            if (path.equals("manastring")) {
                putStatIfAbsent(statsMap, "tconstruct:bowstring", new JsonObject());
            }
        }
    }

    private static Object getStat(Map<?, ?> statsMap, String key) {
        for (Map.Entry<?, ?> e : statsMap.entrySet()) {
            if (e.getKey() != null && e.getKey().toString().equals(key)) {
                return e.getValue();
            }
        }
        return null;
    }

    private static void removeStat(Map<?, ?> statsMap, String key) {
        try {
            statsMap.keySet().removeIf(k -> k != null && k.toString().equals(key));
        } catch (Exception ignored) {}
    }

    private static void putStatIfAbsent(Map statsMap, String key, Object val) {
        try {
            ResourceLocation rlKey = ResourceLocation.parse(key);
            for (Object k : statsMap.keySet()) {
                if (k != null && k.toString().equals(key)) return;
            }
            statsMap.put(rlKey, val);
        } catch (Exception ignored) {}
    }
}
