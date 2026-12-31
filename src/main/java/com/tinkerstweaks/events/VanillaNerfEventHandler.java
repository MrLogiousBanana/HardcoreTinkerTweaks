package com.tinkerstweaks.events;

import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.item.IModifiable;

@EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class VanillaNerfEventHandler {

    /**
     * Checks if an item belongs to a supported modular tool system (Tinkers' Construct + addons, or Tetra + addons).
     * Never hard-imports Tetra classes so the mod runs cleanly when Tetra is not installed.
     */
    public static boolean isModularTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        if (item instanceof IModifiable || stack.is(TinkerTags.Items.MODIFIABLE)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        String namespace = id.getNamespace();
        if ("tconstruct".equals(namespace) || "tetra".equals(namespace)) {
            return true;
        }
        Class<?> cls = item.getClass();
        while (cls != null && cls != Object.class) {
            if (cls.getName().startsWith("se.mickelus.tetra.")) {
                return true;
            }
            for (Class<?> iface : cls.getInterfaces()) {
                if (iface.getName().startsWith("se.mickelus.tetra.")) {
                    return true;
                }
            }
            cls = cls.getSuperclass();
        }
        return false;
    }

    /**
     * Checks if the item is a standard vanilla/non-modular tool that should be nerfed.
     */
    public static boolean isNerfedVanillaTool(ItemStack stack) {
        if (stack.isEmpty() || isModularTool(stack)) return false;
        Item item = stack.getItem();
        if (item == Items.WOODEN_HOE) {
            return false; // Wooden hoe is permitted for early farming
        }
        return item instanceof DiggerItem || item instanceof SwordItem;
    }

    /**
     * Checks if the item is a nerfed vanilla/non-modular sword.
     */
    public static boolean isNerfedVanillaSword(ItemStack stack) {
        if (stack.isEmpty() || isModularTool(stack)) return false;
        return stack.getItem() instanceof SwordItem;
    }

    /**
     * Checks if the item is a nerfed hoe (all non-modular hoes EXCEPT wooden hoe).
     */
    public static boolean isNerfedVanillaHoe(ItemStack stack) {
        if (stack.isEmpty() || isModularTool(stack)) return false;
        Item item = stack.getItem();
        if (item == Items.WOODEN_HOE) {
            return false;
        }
        return item instanceof HoeItem;
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player != null && !player.isCreative()) {
            ItemStack mainHand = player.getMainHandItem();
            if (isNerfedVanillaTool(mainHand)) {
                event.setNewSpeed(0.05f);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (player != null && !player.isCreative()) {
            ItemStack mainHand = player.getMainHandItem();
            if (isNerfedVanillaTool(mainHand)) {
                if (event.getLevel() instanceof Level level) {
                    level.destroyBlock(event.getPos(), false, player);
                }
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.isCreative()) {
            ItemStack mainHand = player.getMainHandItem();
            if (isNerfedVanillaSword(mainHand)) {
                event.setAmount(0.0f);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getItemAbility() == ItemAbilities.HOE_TILL) {
            ItemStack held = event.getHeldItemStack();
            if (isNerfedVanillaHoe(held)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player != null && !player.isCreative()) {
            ItemStack held = event.getItemStack();
            if (isNerfedVanillaHoe(held)) {
                // Deny using the hoe item itself while still allowing opening chests/doors/tables
                event.setUseItem(TriState.FALSE);
            }
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (isNerfedVanillaTool(stack) || isNerfedVanillaHoe(stack)) {
            event.getToolTip().add(Component.translatable("tooltip.tinkerstweaks.vanilla_nerfed").withStyle(ChatFormatting.RED));
        }
    }
}
