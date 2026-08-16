package com.tinkerstweaks.events;

import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = TetraTinkersTweaks.MOD_ID)
public class VanillaNerfEventHandler {

    /**
     * Checks if the item is a standard vanilla/non-modular tool that should be nerfed.
     */
    public static boolean isNerfedVanillaTool(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id != null) {
            String namespace = id.getNamespace();
            if ("tconstruct".equals(namespace) || "tetra".equals(namespace)) {
                return false;
            }
        }
        if (item instanceof TieredItem tieredItem) {
            return tieredItem.getTier() == Tiers.WOOD ||
                   tieredItem.getTier() == Tiers.STONE ||
                   tieredItem.getTier() == Tiers.IRON ||
                   tieredItem.getTier() == Tiers.GOLD ||
                   tieredItem.getTier() == Tiers.DIAMOND ||
                   tieredItem.getTier() == Tiers.NETHERITE;
        }
        return item instanceof DiggerItem || item instanceof SwordItem;
    }

    /**
     * Checks if the item is a nerfed vanilla/non-modular sword.
     */
    public static boolean isNerfedVanillaSword(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id != null) {
            String namespace = id.getNamespace();
            if ("tconstruct".equals(namespace) || "tetra".equals(namespace)) {
                return false;
            }
        }
        return item instanceof SwordItem;
    }

    /**
     * Checks if the item is a nerfed hoe (all hoes EXCEPT wooden hoe).
     */
    public static boolean isNerfedVanillaHoe(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        if (id != null) {
            String namespace = id.getNamespace();
            if ("tconstruct".equals(namespace) || "tetra".equals(namespace)) {
                return false;
            }
        }
        if (item == Items.WOODEN_HOE) {
            return false; // Wooden hoe is permitted for early farming
        }
        return item instanceof HoeItem;
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player != null && !player.isCreative()) {
            ItemStack mainHand = player.getMainHandItem();
            if (isNerfedVanillaTool(mainHand)) {
                // Set speed to ultra-slow (slower than bare fist)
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
                    // Destroy block with particle effects and break sound, but with ZERO item drops
                    level.destroyBlock(event.getPos(), false, player);
                }
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getSource().getEntity() instanceof Player player && !player.isCreative()) {
            ItemStack mainHand = player.getMainHandItem();
            if (isNerfedVanillaSword(mainHand)) {
                // Reduce damage to zero
                event.setAmount(0.0f);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockToolModification(BlockEvent.BlockToolModificationEvent event) {
        if (event.getToolAction() == ToolActions.HOE_TILL) {
            ItemStack held = event.getHeldItemStack();
            if (isNerfedVanillaHoe(held)) {
                // Disable tilling for non-wooden hoes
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
                // Cancel block interaction if trying to till soil
                event.setCanceled(true);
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
