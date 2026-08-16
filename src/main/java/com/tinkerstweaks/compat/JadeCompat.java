package com.tinkerstweaks.compat;

import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.TinkerTools;

import java.util.ArrayList;
import java.util.List;

public class JadeCompat {

    private static List<ItemStack> PROGRESSION_PICKAXES = null;

    private static ItemStack makeHonedPick(IModifiable pick, String materialName, String modifierName) {
        try {
            ItemStack stack = ToolBuildHandler.createSingleMaterial(pick, MaterialVariant.of(MaterialVariantId.parse(materialName)));
            ToolStack tool = ToolStack.from(stack);
            tool.addModifier(new ModifierId("tinkerstweaks", modifierName), 1);
            tool.rebuildStats();
            return tool.createStack();
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    public static synchronized List<ItemStack> getProgressionPickaxes() {
        if (PROGRESSION_PICKAXES == null) {
            PROGRESSION_PICKAXES = new ArrayList<>();
            try {
                IModifiable pick = TinkerTools.pickaxe.get();
                // Tier 0: Flint (Honed to flint level -> mines Coal, Copper, Lead)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tconstruct:flint", "honed_flint"));
                // Tier 1: Copper (Honed to stone level -> mines Iron, Lapis, Silver)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tconstruct:copper", "honed_stone"));
                // Tier 2: Iron (Honed to iron level -> mines Deepslate, Gold, Zinc)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tconstruct:iron", "honed_iron"));
                // Tier 3: Bronze (Honed to tin/bronze level -> mines Redstone, Obsidian)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tconstruct:bronze", "honed_tin"));
                // Tier 4: Alumite (Honed to diamond/alumite level -> mines Diamonds, Emeralds, Cobalt)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tinkerstweaks:alumite", "honed_diamond"));
                // Tier 5: Cobalt (Honed to cobalt level -> mines Ancient Debris / Netherite)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tconstruct:cobalt", "honed_cobalt"));
                // Tier 6: Manyullyn (Honed to netherite level)
                PROGRESSION_PICKAXES.add(makeHonedPick(pick, "tconstruct:manyullyn", "honed_netherite"));

                PROGRESSION_PICKAXES.removeIf(ItemStack::isEmpty);
            } catch (Exception e) {
                PROGRESSION_PICKAXES.clear();
            }
        }
        return PROGRESSION_PICKAXES;
    }
}
