package com.tinkerstweaks.mixins;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Tier;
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
    private static final Map<String, Integer> TIER_SORT_KEYS = new HashMap<>();

    static {
        // 8-tier progression order matching TierHelper/vanilla.json:
        // wood(0) -> flint(1) -> stone/copper(2) -> iron(3) -> tin/bronze(4) -> diamond/alumite(5) -> cobalt(6) -> netherite(7)
        TIER_COLORS.put("minecraft:wood", 0x8A7356);
        TIER_SORT_KEYS.put("minecraft:wood", 0);

        TIER_COLORS.put("tinkerstweaks:flint", 0x6E6E6E);
        TIER_SORT_KEYS.put("tinkerstweaks:flint", 2);

        // Tier 1: Copper (minecraft:stone)
        TIER_COLORS.put("minecraft:stone", 0xE77C56);
        TIER_SORT_KEYS.put("minecraft:stone", 4);

        // Tier 2: Iron (minecraft:iron)
        TIER_COLORS.put("minecraft:iron", 0xD8D8D8);
        TIER_SORT_KEYS.put("minecraft:iron", 6);

        // Tier 3: Bronze (tinkerstweaks:tin / minecraft:gold)
        TIER_COLORS.put("tinkerstweaks:tin", 0xD48C46);
        TIER_SORT_KEYS.put("tinkerstweaks:tin", 8);

        TIER_COLORS.put("minecraft:gold", 0xD48C46);
        TIER_SORT_KEYS.put("minecraft:gold", 8);

        // Tier 4: Alumite (minecraft:diamond)
        TIER_COLORS.put("minecraft:diamond", 0xE88BE3);
        TIER_SORT_KEYS.put("minecraft:diamond", 10);

        // Tier 5: Cobalt (tinkerstweaks:cobalt)
        TIER_COLORS.put("tinkerstweaks:cobalt", 0x2376DD);
        TIER_SORT_KEYS.put("tinkerstweaks:cobalt", 12);

        // Tier 6: Netherite (minecraft:netherite)
        TIER_COLORS.put("minecraft:netherite", 0x9B429B);
        TIER_SORT_KEYS.put("minecraft:netherite", 14);
    }

    @Inject(method = "sortKey", at = @At("HEAD"), cancellable = true, require = 0)
    private static void onSortKey(Tier tier, CallbackInfoReturnable<Integer> cir) {
        ResourceLocation name = HarvestTiers.getId(tier);
        if (name != null) {
            Integer key = TIER_SORT_KEYS.get(name.toString());
            if (key != null) {
                cir.setReturnValue(key);
            }
        }
    }

    @Inject(method = "makeLevelKey", at = @At("HEAD"), cancellable = true)
    private static void onMakeLevelKey(Tier tier, CallbackInfoReturnable<MutableComponent> cir) {
        ResourceLocation name = HarvestTiers.getId(tier);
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
