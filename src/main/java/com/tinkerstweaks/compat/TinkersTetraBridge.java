package com.tinkerstweaks.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.module.schematic.OutcomeDefinition;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.recipe.material.MaterialRecipeCache;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.tools.TinkerToolParts;

import java.util.List;
import java.util.Optional;

/**
 * Dynamic, zero-hardcode bridge between Neo Tinkers' {@code tconstruct:repair_kit}
 * and Tetra workbench schematics.
 *
 * <ul>
 *   <li>If a material exists in BOTH Tinkers' and Tetra (including addons), bare metal ingots
 *       are blocked on the Tetra workbench and a cast {@code tconstruct:repair_kit} is accepted instead.</li>
 *   <li>If a material exists in Tetra but NOT in Tinkers' (e.g. ancient/forged parts, organics,
 *       or rare addon metals), the direct item continues to work unmodified.</li>
 *   <li>If a material exists in Tinkers' but NOT in Tetra, the repair kit simply yields no outcome.</li>
 * </ul>
 */
public final class TinkersTetraBridge {

    private TinkersTetraBridge() {}

    public static boolean isRepairKit(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(TinkerToolParts.repairKit.get());
    }

    public static boolean hasTinkersMaterial(ItemStack stack) {
        if (stack.isEmpty()) return false;
        try {
            return MaterialRecipeCache.findRecipe(stack) != null;
        } catch (Exception ignored) {
            return false;
        }
    }

    public static boolean isMetalLike(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String path = id.getPath().toLowerCase();
        if (path.contains("ingot") || path.contains("nugget")) {
            return true;
        }
        return stack.getTags().anyMatch(tag -> {
            ResourceLocation loc = tag.location();
            return "c".equals(loc.getNamespace())
                    && (loc.getPath().startsWith("ingots/") || loc.getPath().equals("ingots"));
        });
    }

    /**
     * Converts a metal ingot stack to its corresponding Tinkers' {@code tconstruct:repair_kit}
     * stack (1 repair kit per 2 ingots) for display in Tetra previews / Holosphere.
     */
    public static ItemStack toRepairKit(ItemStack rawStack) {
        if (rawStack == null || rawStack.isEmpty() || !isMetalLike(rawStack)) {
            return rawStack;
        }
        try {
            MaterialVariantId variant = MaterialRecipeCache.getMaterial(rawStack);
            if (variant == null || "unknown".equals(variant.getId().getPath())) {
                return rawStack;
            }
            ItemStack kit = TinkerToolParts.repairKit.get().withMaterial(variant);
            if (!kit.isEmpty()) {
                kit.setCount(Math.max(1, (rawStack.getCount() + 1) / 2));
                return kit;
            }
        } catch (Exception ignored) {}
        return rawStack;
    }

    /**
     * Resolves the matching Tetra {@link OutcomeDefinition} for a {@code tconstruct:repair_kit}
     * by looking up its canonical items in {@link MaterialRecipeCache}.
     */
    public static Optional<OutcomeDefinition> findOutcomeForRepairKit(ItemStack repairKit, OutcomeDefinition[] outcomes, int slot) {
        if (outcomes == null || !isRepairKit(repairKit)) {
            return Optional.empty();
        }
        if (!(repairKit.getItem() instanceof IMaterialItem materialItem)) {
            return Optional.empty();
        }

        MaterialVariantId variant = materialItem.getMaterial(repairKit);
        if (variant == null || "unknown".equals(variant.getId().getPath())) {
            return Optional.empty();
        }

        List<ItemStack> candidates;
        try {
            candidates = MaterialRecipeCache.getItems(variant);
        } catch (Exception ignored) {
            return Optional.empty();
        }

        if (candidates == null || candidates.isEmpty()) {
            return Optional.empty();
        }

        for (ItemStack candidate : candidates) {
            if (candidate == null || candidate.isEmpty()) continue;
            // Match the last outcome in order (same semantics as ConfigSchematic.getOutcomeFromMaterial)
            OutcomeDefinition matched = null;
            for (OutcomeDefinition outcome : outcomes) {
                if (outcome != null
                        && outcome.materialSlot == slot
                        && outcome.material != null
                        && outcome.material.getPredicate() != null
                        && outcome.material.getPredicate().matches(candidate)) {
                    matched = outcome;
                }
            }
            if (matched != null) {
                return Optional.of(matched);
            }
        }
        return Optional.empty();
    }
}
