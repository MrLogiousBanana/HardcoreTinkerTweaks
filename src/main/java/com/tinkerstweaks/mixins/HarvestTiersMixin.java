package com.tinkerstweaks.mixins;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.TierSortingRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import slimeknights.tconstruct.library.utils.HarvestTiers;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = HarvestTiers.class, remap = false)
public class HarvestTiersMixin {

    private static final Map<String, Integer> TIER_COLORS = new HashMap<>();

    static {
        // 8-tier progression colors matching TierHelper/vanilla.json
        TIER_COLORS.put("minecraft:wood", 0x8A7356);
        TIER_COLORS.put("tinkerstweaks:flint", 0x6E6E6E);
        TIER_COLORS.put("minecraft:stone", 0xE77C56);
        TIER_COLORS.put("minecraft:iron", 0xD8D8D8);
        TIER_COLORS.put("tinkerstweaks:tin", 0xD48C46);
        TIER_COLORS.put("minecraft:gold", 0xD48C46);
        TIER_COLORS.put("minecraft:diamond", 0xE88BE3);
        TIER_COLORS.put("tinkerstweaks:cobalt", 0x2376DD);
        TIER_COLORS.put("minecraft:netherite", 0x9B429B);
    }

    @Inject(method = "makeLevelKey", at = @At("HEAD"), cancellable = true)
    private static void onMakeLevelKey(Tier tier, CallbackInfoReturnable<MutableComponent> cir) {
        ResourceLocation name = TierSortingRegistry.getName(tier);
        if (name != null) {
            String key = name.toString();
            Integer color = TIER_COLORS.get(key);
            if (color != null) {
                String translationKey = "stat.tconstruct.harvest_tier." + key.replace(':', '.');
                cir.setReturnValue(Component.translatable(translationKey).withStyle(s -> s.withColor(TextColor.fromRgb(color))));
            }
        }
    }
}
