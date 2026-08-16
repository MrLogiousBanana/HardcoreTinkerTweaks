package com.tinkerstweaks.compat;

import com.tinkerstweaks.TetraTinkersTweaks;
import com.tinkerstweaks.mixins.OutcomeMaterialAccessor;
import com.tinkerstweaks.registry.RegistryHandler;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.schematic.OutcomeMaterial;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.IMaterial;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class TetraMaterialSyncHandler {

    private static final Map<String, MaterialId> TINKERS_SUPPORTED_METALS = new HashMap<>();
    private static final Map<String, Integer> MATERIAL_COLORS = new ConcurrentHashMap<>();
    private static boolean initialized = false;

    public static void init() {
        initFallbackColors();
        if (DataManager.instance != null && DataManager.instance.materialData != null) {
            DataManager.instance.materialData.onReload(TetraMaterialSyncHandler::synchronizeMaterials);
            TetraTinkersTweaks.LOGGER.info("[TetraSync] Registered Tetra material reload hook!");
        }
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        synchronizeMaterials();
    }

    public static synchronized void synchronizeMaterials() {
        if (DataManager.instance == null || DataManager.instance.materialData == null) {
            return;
        }

        TINKERS_SUPPORTED_METALS.clear();

        // 1. Collect all active materials from TConstruct MaterialRegistry
        try {
            Collection<IMaterial> tcMaterials = MaterialRegistry.getMaterials();
            for (IMaterial mat : tcMaterials) {
                ResourceLocation id = mat.getIdentifier();
                if (id != null && !id.equals(IMaterial.UNKNOWN_ID)) {
                    MaterialId matId = new MaterialId(id);
                    String norm = normalizeKey(id.getPath());
                    TINKERS_SUPPORTED_METALS.put(norm, matId);
                    TINKERS_SUPPORTED_METALS.put(id.getPath().toLowerCase(), matId);
                }
            }
        } catch (Exception e) {
            TetraTinkersTweaks.LOGGER.warn("[TetraSync] Could not read TConstruct MaterialRegistry: {}", e.getMessage());
        }

        // 2. Scan all registered Molten fluids across all active mods
        try {
            for (Fluid fluid : ForgeRegistries.FLUIDS) {
                ResourceLocation id = ForgeRegistries.FLUIDS.getKey(fluid);
                if (id != null) {
                    String path = id.getPath().toLowerCase();
                    if (path.startsWith("molten_") || path.startsWith("liquid_")) {
                        String clean = path.replace("molten_", "").replace("liquid_", "")
                                .replace("_flowing", "").replace("_still", "").replace("_fluid", "");
                        String norm = normalizeKey(clean);
                        if (!TINKERS_SUPPORTED_METALS.containsKey(norm)) {
                            MaterialId dynamicId = new MaterialId(id.getNamespace(), norm);
                            TINKERS_SUPPORTED_METALS.put(norm, dynamicId);
                            TINKERS_SUPPORTED_METALS.put(clean, dynamicId);
                        }
                    }
                }
            }
        } catch (Exception ignored) {}

        TetersBaselineMetals();

        TetraTinkersTweaks.LOGGER.info("[TetraSync] Recognized Tinkers metal/fluid identifiers count: {}", TINKERS_SUPPORTED_METALS.size());

        // 3. Iterate through all loaded Tetra materials
        Map<ResourceLocation, MaterialData> tetraMap = DataManager.instance.materialData.getData();
        if (tetraMap == null || tetraMap.isEmpty()) {
            return;
        }

        Set<String> processedMetals = new HashSet<>();
        int enabledCount = 0;
        int hiddenCount = 0;
        List<String> enabledList = new ArrayList<>();
        List<String> hiddenList = new ArrayList<>();

        for (Map.Entry<ResourceLocation, MaterialData> entry : tetraMap.entrySet()) {
            ResourceLocation loc = entry.getKey();
            MaterialData mat = entry.getValue();
            if (mat == null) continue;

            String rawKey = mat.key != null ? mat.key : loc.getPath();
            String norm = normalizeKey(rawKey);

            // Synchronize toolLevel with our unified Iguana 8-tier progression
            int mappedTier = getIguanaToolLevel(norm, mat.toolLevel);
            if (mappedTier > 0) {
                mat.toolLevel = mappedTier;
            }

            // Ensure starter materials (flint, wood, stone, bone) only require Level 1 Hammer
            String category = mat.category != null ? mat.category.toLowerCase() : "";
            if (mat.requiredTools != null && mat.requiredTools.levelMap != null) {
                if ("flint".equals(norm) || "wood".equals(category) || "bone".equals(category) || "stone".equals(category)) {
                    for (Map.Entry<net.minecraftforge.common.ToolAction, Float> toolEntry : mat.requiredTools.levelMap.entrySet()) {
                        if (toolEntry.getKey().name().toLowerCase().contains("hammer")) {
                            toolEntry.setValue(1.0f);
                        }
                    }
                }
            }

            // Extract Tetra material tint color if present
            if (mat.tints != null && mat.tints.texture != 0) {
                int color = mat.tints.texture;
                if ((color & 0xFF000000) == 0) {
                    color |= 0xFF000000;
                }
                MATERIAL_COLORS.put(norm, color);
                MATERIAL_COLORS.put(rawKey.toLowerCase(), color);
                MATERIAL_COLORS.put(loc.getPath().toLowerCase(), color);
            }

            if ("metal".equals(category)) {
                MaterialId tcMatId = TINKERS_SUPPORTED_METALS.get(norm);
                if (tcMatId == null) {
                    tcMatId = TINKERS_SUPPORTED_METALS.get(rawKey.toLowerCase());
                }

                // If this is a valid Tinkers metal AND not a duplicate
                if (tcMatId != null && !processedMetals.contains(norm)) {
                    mat.hidden = false;
                    mat.hiddenOutcomes = false;
                    processedMetals.add(norm);

                    // Update MaterialData.material to strictly use the Assembly Part
                    if (RegistryHandler.ASSEMBLY_PART.get() instanceof IMaterialItem partItem) {
                        ItemStack part = partItem.withMaterial(MaterialVariantId.create(tcMatId, ""));
                        if (!part.isEmpty()) {
                            if (mat.material == null) {
                                mat.material = new OutcomeMaterial();
                            }
                            mat.material.count = 1;
                            try {
                                OutcomeMaterialAccessor accessor = (OutcomeMaterialAccessor) (Object) mat.material;
                                accessor.setItemStacks(Collections.singletonList(part));
                                accessor.setTagLocation(null);
                                accessor.setPredicate(ItemPredicate.Builder.item().of(RegistryHandler.ASSEMBLY_PART.get()).build());
                            } catch (Exception ignored) {}
                        }
                    }

                    enabledCount++;
                    enabledList.add(norm + " (" + loc + ") [Tier " + mat.toolLevel + "]");
                } else {
                    // Either unsupported metal (no molten fluid) OR duplicate -> HIDE
                    mat.hidden = true;
                    mat.hiddenOutcomes = true;
                    hiddenCount++;
                    hiddenList.add(norm + " (" + loc + ")");
                }
            }
        }

        TetraTinkersTweaks.LOGGER.info("[TetraSync] Sync Results -> ENABLED ({}): {}", enabledCount, enabledList);
        TetraTinkersTweaks.LOGGER.info("[TetraSync] Sync Results -> HIDDEN ({}): {}", hiddenCount, hiddenList);
        initialized = true;
    }

    public static int getIguanaToolLevel(String normKey, int currentLevel) {
        if (normKey == null) return currentLevel;
        switch (normKey) {
            case "wood":
            case "gold":
                return 0; // minecraft:wood / gold
            case "flint":
            case "bone":
                return 1; // tinkerstweaks:flint
            case "stone":
            case "granite":
            case "diorite":
            case "andesite":
            case "blackstone":
                return 2; // minecraft:stone
            case "copper":
            case "iron":
            case "lead":
            case "silver":
                return 3; // minecraft:iron
            case "tin":
            case "zinc":
            case "bronze":
            case "brass":
            case "nickel":
            case "electrum":
                return 4; // tinkerstweaks:tin
            case "steel":
            case "diamond":
            case "knightmetal":
            case "steeleaf":
            case "ironwood":
            case "manasteel":
            case "obsidian":
            case "cincinnasite":
            case "invar":
            case "constantan":
            case "osmium":
                return 5; // minecraft:diamond
            case "cobalt":
            case "alumite":
            case "rose_gold":
            case "slimesteel":
            case "amethyst_bronze":
                return 6; // tinkerstweaks:cobalt
            case "netherite":
            case "manyullyn":
            case "fiery_metal":
            case "desh":
            case "ostrum":
            case "calorite":
            case "queens_slime":
            case "hepatizon":
            case "refined_glowstone":
            case "refined_obsidian":
                return 7; // minecraft:netherite
            default:
                return currentLevel;
        }
    }

    private static void initFallbackColors() {
        MATERIAL_COLORS.put("iron", 0xFFD8D8D8);
        MATERIAL_COLORS.put("copper", 0xFFE0734D);
        MATERIAL_COLORS.put("gold", 0xFFFFE145);
        MATERIAL_COLORS.put("cobalt", 0xFF23549C);
        MATERIAL_COLORS.put("manyullyn", 0xFF9244A4);
        MATERIAL_COLORS.put("alumite", 0xFFFF8AD8);
        MATERIAL_COLORS.put("bronze", 0xFFD18A42);
        MATERIAL_COLORS.put("steel", 0xFF808588);
        MATERIAL_COLORS.put("silver", 0xFFD6F2F5);
        MATERIAL_COLORS.put("lead", 0xFF575E75);
        MATERIAL_COLORS.put("tin", 0xFFB5C9CC);
        MATERIAL_COLORS.put("zinc", 0xFFD0D7B7);
        MATERIAL_COLORS.put("brass", 0xFFEBB844);
        MATERIAL_COLORS.put("electrum", 0xFFF0E573);
        MATERIAL_COLORS.put("rose_gold", 0xFFF5B5A1);
        MATERIAL_COLORS.put("pig_iron", 0xFFEF9E9B);
        MATERIAL_COLORS.put("queens_slime", 0xFF3A8A62);
        MATERIAL_COLORS.put("hepatizon", 0xFF60496B);
        MATERIAL_COLORS.put("slimesteel", 0xFF75E8C8);
        MATERIAL_COLORS.put("netherite", 0xFF4C4143);
        MATERIAL_COLORS.put("knightmetal", 0xFFB8DE90);
        MATERIAL_COLORS.put("steeleaf", 0xFF6A9E58);
        MATERIAL_COLORS.put("ironwood", 0xFF735D4C);
        MATERIAL_COLORS.put("fiery_metal", 0xFFDF4010);
        MATERIAL_COLORS.put("osmium", 0xFF84B5D6);
        MATERIAL_COLORS.put("manasteel", 0xFF4698E3);
        MATERIAL_COLORS.put("desh", 0xFFD67E36);
        MATERIAL_COLORS.put("ostrum", 0xFF75516B);
        MATERIAL_COLORS.put("calorite", 0xFF962D2A);
        MATERIAL_COLORS.put("nickel", 0xFFC2BA93);
        MATERIAL_COLORS.put("invar", 0xFFA3A8A0);
        MATERIAL_COLORS.put("constantan", 0xFFD68A5E);
    }

    public static int getMaterialColor(String matKey) {
        if (matKey == null) return 0xFFFFFFFF;
        String norm = normalizeKey(matKey);
        Integer color = MATERIAL_COLORS.get(norm);
        if (color == null) {
            color = MATERIAL_COLORS.get(matKey.toLowerCase());
        }
        return color != null ? color : 0xFFFFFFFF;
    }

    private static void TetersBaselineMetals() {
        String[] baseline = {
                "iron", "copper", "gold", "bronze", "cobalt", "manyullyn",
                "alumite", "steel", "silver", "lead", "tin", "zinc", "brass",
                "rose_gold", "pig_iron", "queens_slime", "hepatizon", "slimesteel",
                "electrum", "deorum", "cincinnasite", "nickel", "invar", "constantan",
                "osmium", "refined_glowstone", "refined_obsidian", "amethyst_bronze",
                "knightmetal", "fiery_metal", "ironwood", "steeleaf"
        };
        for (String b : baseline) {
            String norm = normalizeKey(b);
            if (!TINKERS_SUPPORTED_METALS.containsKey(norm)) {
                MaterialId id = new MaterialId(TetraTinkersTweaks.MOD_ID, norm);
                TINKERS_SUPPORTED_METALS.put(norm, id);
                TINKERS_SUPPORTED_METALS.put(b, id);
            }
        }
    }

    public static String normalizeKey(String key) {
        if (key == null) return "";
        String s = key.toLowerCase();
        if (s.contains(":")) s = s.substring(s.indexOf(':') + 1);
        if (s.contains("/")) s = s.substring(s.lastIndexOf('/') + 1);
        s = s.replace("ad_astra_", "").replace("betterend_", "").replace("betternether_", "")
             .replace("create_", "").replace("ms_", "").replace("silentgear_", "").replace("twilightforest_", "")
             .replace("_ingot", "").replace("ingot_", "");
        if (s.equals("fiery_metal") || s.equals("fiery")) s = "fiery_metal";
        return s;
    }

    public static boolean isMetalSupported(String metalName) {
        if (metalName == null) return false;
        String norm = normalizeKey(metalName);
        return TINKERS_SUPPORTED_METALS.containsKey(norm) || TINKERS_SUPPORTED_METALS.containsKey(metalName.toLowerCase());
    }

    public static MaterialId getSupportedMaterialId(String metalName) {
        if (metalName == null) return null;
        String norm = normalizeKey(metalName);
        MaterialId id = TINKERS_SUPPORTED_METALS.get(norm);
        if (id == null) id = TINKERS_SUPPORTED_METALS.get(metalName.toLowerCase());
        return id;
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
