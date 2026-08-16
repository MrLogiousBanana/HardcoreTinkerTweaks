package com.tinkerstweaks.mixins;

import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import se.mickelus.tetra.module.schematic.OutcomeMaterial;

import java.util.Collection;

@Mixin(value = OutcomeMaterial.class, remap = false)
public interface OutcomeMaterialAccessor {
    @Accessor("itemStacks")
    void setItemStacks(Collection<ItemStack> itemStacks);

    @Accessor("tagLocation")
    void setTagLocation(TagKey<Item> tagLocation);

    @Accessor("predicate")
    void setPredicate(ItemPredicate predicate);
}
