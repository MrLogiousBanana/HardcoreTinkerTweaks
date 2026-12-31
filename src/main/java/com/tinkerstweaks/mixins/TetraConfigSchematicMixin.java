package com.tinkerstweaks.mixins;

import com.tinkerstweaks.compat.TinkersTetraBridge;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.module.schematic.ConfigSchematic;
import se.mickelus.tetra.module.schematic.OutcomeDefinition;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.SchematicDefinition;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(value = ConfigSchematic.class, remap = false)
public abstract class TetraConfigSchematicMixin {

    @Shadow
    private SchematicDefinition definition;

    private boolean isExemptSlot() {
        if (this.definition == null || this.definition.slots == null) return false;
        for (String slot : this.definition.slots) {
            if (slot != null) {
                if (slot.startsWith("bow/") || slot.startsWith("crossbow/") || 
                    slot.startsWith("shield/") || slot.startsWith("toolbelt/") || 
                    slot.startsWith("holo/")) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean isHammer() {
        if (this.definition == null) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        String locKey = this.definition.localizationKey != null ? this.definition.localizationKey.toLowerCase() : "";
        return key.contains("hammer") || locKey.contains("hammer");
    }

    private boolean isButt() {
        if (this.definition == null) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        return key.contains("butt");
    }

    private boolean isFuller() {
        if (this.definition == null) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        return key.contains("fuller");
    }

    private boolean isBlade() {
        if (this.definition == null || isExemptSlot() || isHammer() || isButt() || isFuller()) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && s.contains("blade")) return true;
            }
        }
        return key.contains("blade") || key.contains("machete") || key.contains("knife") || key.contains("stonecutter");
    }

    private boolean isToolHead() {
        if (this.definition == null || isExemptSlot() || isHammer() || isButt() || isFuller() || isBlade()) return false;
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && (s.contains("head") || s.contains("double/head"))) return true;
            }
        }
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        return key.contains("pickaxe") || key.contains("axe") || key.contains("shovel") || 
               key.contains("hoe") || key.contains("claw") || key.contains("sickle") || 
               key.contains("adze") || key.contains("extractor") || key.contains("earthpiercer") || 
               key.contains("spear") || key.contains("trident");
    }

    private boolean isHandle() {
        if (this.definition == null || isExemptSlot()) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        if (key.contains("handle") || key.contains("hilt")) return true;
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && (s.contains("handle") || s.contains("hilt"))) return true;
            }
        }
        return false;
    }

    private boolean isGuard() {
        if (this.definition == null || isExemptSlot()) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        if (key.contains("guard") || key.contains("ring")) return true;
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && s.contains("guard")) return true;
            }
        }
        return false;
    }

    private boolean isPommel() {
        if (this.definition == null || isExemptSlot()) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        if (key.contains("pommel") || key.contains("counterweight") || key.contains("grip_loop")) return true;
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && s.contains("pommel")) return true;
            }
        }
        return false;
    }

    private boolean isBinding() {
        if (this.definition == null || isExemptSlot()) return false;
        String key = this.definition.key != null ? this.definition.key.toLowerCase() : "";
        if (key.contains("binding") || key.contains("strap")) return true;
        if (this.definition.slots != null) {
            for (String s : this.definition.slots) {
                if (s != null && s.contains("binding")) return true;
            }
        }
        return false;
    }

    private static boolean isAncientTetraMaterial(String str) {
        if (str == null) return false;
        String s = str.toLowerCase();
        return s.contains("forged_") || s.contains("vent_plate") || s.contains("combustion")
                || s.contains("stabilizer") || s.contains("fracture") || s.contains("chilling")
                || s.contains("insulator") || s.contains("quicklatch") || s.contains("ancient");
    }

    private boolean isAllowedMaterial(String category, String matKey) {
        if (isExemptSlot() || isHammer() || isAncientTetraMaterial(matKey)) {
            return true; // No restrictions for exempted slots, hammers, or ancient Tetra materials
        }

        category = category != null ? category.toLowerCase() : "";
        matKey = matKey != null ? matKey.toLowerCase() : "";

        // 1. Handles: Blacklist (Disallow metal, stone, flint, gem) -> Allow all organics & other materials!
        if (isHandle()) {
            if ("metal".equals(category) || "stone".equals(category) || "gem".equals(category) || matKey.contains("flint")) {
                return false;
            }
            return true;
        }

        // 2. Fuller / Кровосток & Butt / Обух: Strictly Metals & Forged Beam
        if (isFuller() || isButt()) {
            if (matKey.contains("forged_beam") || matKey.contains("forged_mesh")) {
                return true;
            }
            return "metal".equals(category);
        }

        // 3. Combat Blades / Клинки: Metals & Forged Items only (No stone, No flint, No wood, No bone, No gems)
        if (isBlade()) {
            if ("stone".equals(category) || "wood".equals(category) || "bone".equals(category) || "gem".equals(category)) {
                return false;
            }
            return "metal".equals(category) || "misc".equals(category) || "rod".equals(category);
        }

        // 4. Working Tool Heads / Оголовье: Flint, Metals & Forged Items only (No ordinary stone, No wood, No bone, No gems)
        if (isToolHead()) {
            if ("stone".equals(category)) {
                return matKey.contains("flint");
            }
            if ("wood".equals(category) || "bone".equals(category) || "gem".equals(category)) {
                return false;
            }
            return "metal".equals(category) || "misc".equals(category) || "rod".equals(category);
        }

        // 5. Guards: Metals, Bones, Gems, Forged materials (NO wood, NO stone, NO flint)
        if (isGuard()) {
            if ("stone".equals(category) || "wood".equals(category) || matKey.contains("flint")) {
                return false;
            }
            return true;
        }

        // 6. Pommels: Metals, Bones, Wood, Gems, Leather/Fibre (No ordinary stone)
        if (isPommel()) {
            if ("stone".equals(category) || matKey.contains("flint")) {
                return false;
            }
            return true;
        }

        // 7. Bindings: Fibre & Skin (and metal bolt)
        if (isBinding()) {
            if ("stone".equals(category) || "wood".equals(category)) {
                return false;
            }
            return true;
        }

        return true;
    }

    @Inject(method = "getOutcomeFromMaterial", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_filterOutcome(ItemStack stack, int slotIndex, CallbackInfoReturnable<Optional<OutcomeDefinition>> cir) {
        if (stack.isEmpty() || this.definition == null || isExemptSlot() || isHammer()) {
            return;
        }

        // 0. If the player inserted a Tinkers' Repair Kit, resolve it dynamically to the matching Tetra outcome
        if (TinkersTetraBridge.isRepairKit(stack)) {
            Optional<OutcomeDefinition> matched = TinkersTetraBridge.findOutcomeForRepairKit(stack, this.definition.outcomes, slotIndex);
            cir.setReturnValue(matched);
            return;
        }

        String itemName = stack.getItem().getDescriptionId().toLowerCase();
        if (isAncientTetraMaterial(itemName)) {
            return; // Never ban ancient/forged Tetra components!
        }

        // 0b. Block bare metal ingots ONLY if Tinkers' Construct has a castable material (repair_kit) for them
        if (!isHandle() && TinkersTetraBridge.isMetalLike(stack) && TinkersTetraBridge.hasTinkersMaterial(stack)) {
            cir.setReturnValue(Optional.empty());
            return;
        }

        // 1. Reject metals, gems, stone, and flint for handles (Blacklist)
        if (isHandle()) {
            if (itemName.contains("ingot") || itemName.contains("nugget") || itemName.contains("metal") || 
                itemName.contains("raw_") || itemName.contains("diamond") || itemName.contains("emerald") ||
                itemName.contains("stone") || itemName.contains("cobble") || itemName.contains("granite") ||
                itemName.contains("diorite") || itemName.contains("andesite") || itemName.contains("flint") ||
                itemName.contains("blackstone") || itemName.contains("obsidian")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 2. Reject non-metals for Fuller and Butt
        if (isFuller() || isButt()) {
            if (itemName.contains("wood") || itemName.contains("plank") || itemName.contains("log") || 
                itemName.contains("bone") || itemName.contains("stone") || itemName.contains("cobble")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 3. Reject stone, flint, wood, bone, and gems for Combat Blades
        if (isBlade()) {
            if (itemName.contains("cobble") || itemName.contains("granite") || itemName.contains("diorite") ||
                itemName.contains("andesite") || itemName.contains("blackstone") || itemName.contains("flint") ||
                itemName.contains("wood") || itemName.contains("plank") || itemName.contains("log") || itemName.contains("bone") ||
                itemName.contains("diamond") || itemName.contains("emerald") || itemName.contains("amethyst") ||
                itemName.contains("quartz") || itemName.contains("ruby") || itemName.contains("sapphire") ||
                itemName.contains("gem") || itemName.contains("crystal")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 4. Reject ordinary stone, wood, bone, and gems for Tool Heads (allow flint)
        if (isToolHead()) {
            if (itemName.contains("cobble") || itemName.contains("granite") || itemName.contains("diorite") ||
                itemName.contains("andesite") || itemName.contains("blackstone") || itemName.contains("stone_bricks") ||
                itemName.contains("wood") || itemName.contains("plank") || itemName.contains("log") || itemName.contains("bone") ||
                itemName.contains("diamond") || itemName.contains("emerald") || itemName.contains("amethyst") ||
                itemName.contains("quartz") || itemName.contains("ruby") || itemName.contains("sapphire") ||
                itemName.contains("gem") || itemName.contains("crystal")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 5. Reject stone, flint, and wood for guards
        if (isGuard()) {
            if (itemName.contains("cobble") || itemName.contains("granite") || itemName.contains("diorite") ||
                itemName.contains("andesite") || itemName.contains("blackstone") || itemName.contains("flint") ||
                itemName.contains("wood") || itemName.contains("plank") || itemName.contains("log")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }

        // 6. Reject stone for pommels
        if (isPommel()) {
            if (itemName.contains("cobble") || itemName.contains("granite") || itemName.contains("diorite") ||
                itemName.contains("andesite") || itemName.contains("blackstone") || itemName.contains("flint")) {
                cir.setReturnValue(Optional.empty());
                return;
            }
        }
    }

    @Inject(method = "getRequiredQuantity", at = @At("RETURN"), cancellable = true)
    private void tinkerstweaks_repairKitQuantity(ItemStack itemStack, int index, ItemStack materialStack, CallbackInfoReturnable<Integer> cir) {
        if (!isExemptSlot() && !isHammer() && TinkersTetraBridge.isRepairKit(materialStack)) {
            int rawCount = cir.getReturnValue();
            if (rawCount > 0) {
                // 1 repair_kit equals 2 ingots (180 mB)
                cir.setReturnValue(Math.max(1, (rawCount + 1) / 2));
            }
        }
    }

    @Shadow
    public abstract boolean acceptsMaterial(ItemStack itemStack, String itemSlot, int index, ItemStack materialStack);

    @Shadow
    public abstract int getRequiredQuantity(ItemStack itemStack, int index, ItemStack materialStack);

    @Inject(method = "isMaterialsValid", at = @At("RETURN"), cancellable = true)
    private void tinkerstweaks_repairKitMaterialsValid(ItemStack itemStack, String itemSlot, ItemStack[] materials, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || isExemptSlot() || isHammer() || this.definition == null || materials == null) {
            return;
        }
        boolean hasRepairKit = false;
        for (int i = 0; i < this.definition.materialSlotCount && i < materials.length; i++) {
            if (TinkersTetraBridge.isRepairKit(materials[i])) {
                hasRepairKit = true;
                break;
            }
        }
        if (!hasRepairKit || materials.length < this.definition.materialSlotCount) {
            return;
        }
        for (int i = 0; i < this.definition.materialSlotCount; i++) {
            if (!acceptsMaterial(itemStack, itemSlot, i, materials[i])
                    || materials[i].getCount() < getRequiredQuantity(itemStack, i, materials[i])) {
                return;
            }
        }
        cir.setReturnValue(true);
    }

    @Inject(method = "getPreviews", at = @At("RETURN"), cancellable = true)
    private void tinkerstweaks_filterPreviews(ItemStack target, String slot, CallbackInfoReturnable<OutcomePreview[]> cir) {
        OutcomePreview[] previews = cir.getReturnValue();
        if (previews == null || previews.length == 0 || isExemptSlot() || isHammer()) return;

        List<OutcomePreview> filtered = new ArrayList<>();
        for (OutcomePreview preview : previews) {
            if (preview == null) continue;

            String cat = preview.category != null ? preview.category.toLowerCase() : "";
            String matKey = preview.variantKey != null ? preview.variantKey : "";
            if (matKey.contains("/")) {
                matKey = matKey.substring(matKey.lastIndexOf('/') + 1);
            }
            matKey = matKey.toLowerCase();

            if (isAllowedMaterial(cat, matKey)) {
                if (!isHandle() && preview.materials != null && preview.materials.length > 0) {
                    ItemStack[] replaced = new ItemStack[preview.materials.length];
                    for (int i = 0; i < preview.materials.length; i++) {
                        ItemStack mat = preview.materials[i];
                        String desc = (mat != null && !mat.isEmpty()) ? mat.getItem().getDescriptionId().toLowerCase() : "";
                        replaced[i] = (mat != null && !mat.isEmpty() && !isAncientTetraMaterial(desc))
                                ? TinkersTetraBridge.toRepairKit(mat)
                                : mat;
                    }
                    preview.materials = replaced;
                }
                filtered.add(preview);
            }
        }
        cir.setReturnValue(filtered.toArray(new OutcomePreview[0]));
    }
}
