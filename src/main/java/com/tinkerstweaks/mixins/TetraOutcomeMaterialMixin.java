package com.tinkerstweaks.mixins;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.module.schematic.OutcomeMaterial;

import java.util.Collection;

@Mixin(value = OutcomeMaterial.class, remap = false)
public class TetraOutcomeMaterialMixin {

    @Shadow
    protected Collection<ItemStack> itemStacks;

    @Shadow
    protected TagKey<Item> tagLocation;

    @Shadow
    private ItemPredicate predicate;

    @Inject(method = "getPredicate", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_getPredicate(CallbackInfoReturnable<ItemPredicate> cir) {
        if (this.predicate == null && this.itemStacks != null && !this.itemStacks.isEmpty()) {
            cir.setReturnValue(ItemPredicate.Builder.item().build());
        }
    }

    @Inject(method = "getApplicableItemStacks", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_getApplicableItemStacks(CallbackInfoReturnable<ItemStack[]> cir) {
        if (this.itemStacks != null && !this.itemStacks.isEmpty()) {
            cir.setReturnValue(this.itemStacks.toArray(new ItemStack[0]));
        }
    }

    @Inject(method = "getDisplayNames", at = @At("HEAD"), cancellable = true)
    private void tinkerstweaks_getDisplayNames(CallbackInfoReturnable<Component[]> cir) {
        if (this.itemStacks != null && !this.itemStacks.isEmpty()) {
            cir.setReturnValue(this.itemStacks.stream().map(ItemStack::getHoverName).toArray(Component[]::new));
        }
    }
}
