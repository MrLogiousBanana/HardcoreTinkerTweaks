package com.tinkerstweaks.registry;

import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class RegistryHandler {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TetraTinkersTweaks.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TetraTinkersTweaks.MOD_ID);
    public static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, TetraTinkersTweaks.MOD_ID);
    public static final DeferredRegister<net.minecraftforge.fluids.FluidType> FLUID_TYPES = DeferredRegister.create(net.minecraftforge.registries.ForgeRegistries.Keys.FLUID_TYPES, TetraTinkersTweaks.MOD_ID);

    // Blocks
    public static final RegistryObject<net.minecraft.world.level.block.Block> ALUMITE_BLOCK = BLOCKS.register("alumite_block",
            () -> new net.minecraft.world.level.block.Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of()
                    .mapColor(net.minecraft.world.level.material.MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(net.minecraft.world.level.block.SoundType.METAL)));

    // Items
    public static final RegistryObject<Item> ALUMITE_INGOT = ITEMS.register("alumite_ingot",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ALUMITE_NUGGET = ITEMS.register("alumite_nugget",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ALUMITE_BLOCK_ITEM = ITEMS.register("alumite_block",
            () -> new net.minecraft.world.item.BlockItem(ALUMITE_BLOCK.get(), new Item.Properties()));
    
    // Fluids
    public static final RegistryObject<net.minecraftforge.fluids.FluidType> MOLTEN_ALUMITE_TYPE = FLUID_TYPES.register("molten_alumite",
            () -> new net.minecraftforge.fluids.FluidType(net.minecraftforge.fluids.FluidType.Properties.create()
                    .descriptionId("fluid.tinkerstweaks.molten_alumite")
                    .fallDistanceModifier(0F)
                    .canExtinguish(false)
                    .canHydrate(false)
                    .motionScale(0.007D)
                    .temperature(1300)
                    .density(2000)
                    .viscosity(10000)
                    .lightLevel(10)
                    .sound(net.minecraftforge.common.SoundActions.BUCKET_FILL, net.minecraft.sounds.SoundEvents.BUCKET_FILL_LAVA)
                    .sound(net.minecraftforge.common.SoundActions.BUCKET_EMPTY, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY_LAVA)) {
                @Override
                public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions() {
                        private static final net.minecraft.resources.ResourceLocation STILL_TEXTURE = new net.minecraft.resources.ResourceLocation("tinkerstweaks", "fluid/molten_alumite_still");
                        private static final net.minecraft.resources.ResourceLocation FLOWING_TEXTURE = new net.minecraft.resources.ResourceLocation("tinkerstweaks", "fluid/molten_alumite_flow");
                        
                        @Override
                        public net.minecraft.resources.ResourceLocation getStillTexture() { return STILL_TEXTURE; }
                        @Override
                        public net.minecraft.resources.ResourceLocation getFlowingTexture() { return FLOWING_TEXTURE; }
                        @Override
                        public int getTintColor() { return 0xFFFFFFFF; }
                    });
                }
            });

    public static final RegistryObject<net.minecraft.world.level.material.FlowingFluid> MOLTEN_ALUMITE_SOURCE = FLUIDS.register("molten_alumite",
            () -> new net.minecraftforge.fluids.ForgeFlowingFluid.Source(RegistryHandler.MOLTEN_ALUMITE_PROPERTIES));
    public static final RegistryObject<net.minecraft.world.level.material.FlowingFluid> MOLTEN_ALUMITE_FLOWING = FLUIDS.register("flowing_molten_alumite",
            () -> new net.minecraftforge.fluids.ForgeFlowingFluid.Flowing(RegistryHandler.MOLTEN_ALUMITE_PROPERTIES));
    
    public static final RegistryObject<net.minecraft.world.level.block.LiquidBlock> MOLTEN_ALUMITE_BLOCK = BLOCKS.register("molten_alumite",
            () -> new net.minecraft.world.level.block.LiquidBlock(MOLTEN_ALUMITE_SOURCE, net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().replaceable().noCollission().strength(100.0F).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).noLootTable().liquid().sound(net.minecraft.world.level.block.SoundType.EMPTY)));
    
    public static final RegistryObject<Item> MOLTEN_ALUMITE_BUCKET = ITEMS.register("molten_alumite_bucket",
            () -> new net.minecraft.world.item.BucketItem(MOLTEN_ALUMITE_SOURCE, new Item.Properties().craftRemainder(net.minecraft.world.item.Items.BUCKET).stacksTo(1)));
    
    private static final net.minecraftforge.fluids.ForgeFlowingFluid.Properties MOLTEN_ALUMITE_PROPERTIES = new net.minecraftforge.fluids.ForgeFlowingFluid.Properties(
            MOLTEN_ALUMITE_TYPE, MOLTEN_ALUMITE_SOURCE, MOLTEN_ALUMITE_FLOWING)
            .bucket(MOLTEN_ALUMITE_BUCKET).block(MOLTEN_ALUMITE_BLOCK);

    public static final RegistryObject<Item> TETRA_BLADE_BLANK_CAST = ITEMS.register("tetra_blade_blank_cast",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> TETRA_HEAD_BLANK_CAST = ITEMS.register("tetra_head_blank_cast",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> TETRA_HANDLE_BLANK_CAST = ITEMS.register("tetra_handle_blank_cast",
            () -> new Item(new Item.Properties().stacksTo(1)));

    // Assembly Part (Single repair kit / 1 ingot value)
    public static final RegistryObject<Item> ASSEMBLY_PART = ITEMS.register("assembly_part",
            () -> new slimeknights.tconstruct.tools.item.RepairKitItem(new Item.Properties(), 1.0f));

    public static final RegistryObject<Item> ASSEMBLY_PART_CAST = ITEMS.register("assembly_part_cast",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ASSEMBLY_PART_SAND_CAST = ITEMS.register("assembly_part_sand_cast",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ASSEMBLY_PART_RED_SAND_CAST = ITEMS.register("assembly_part_red_sand_cast",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final net.minecraft.world.item.Tier TINKERS_FLINT = new net.minecraftforge.common.ForgeTier(
            1, 100, 4.0f, 1.0f, 10, 
            net.minecraft.tags.BlockTags.create(new net.minecraft.resources.ResourceLocation("tinkerstweaks", "needs_flint_tool")),
            () -> net.minecraft.world.item.crafting.Ingredient.EMPTY);

    public static final net.minecraft.world.item.Tier TINKERS_TIN = new net.minecraftforge.common.ForgeTier(
            2, 250, 6.0f, 2.0f, 14, 
            net.minecraft.tags.BlockTags.create(new net.minecraft.resources.ResourceLocation("tinkerstweaks", "needs_tin_tool")),
            () -> net.minecraft.world.item.crafting.Ingredient.EMPTY);

    public static final net.minecraft.world.item.Tier TINKERS_COBALT = new net.minecraftforge.common.ForgeTier(
            5, 250, 6.0f, 2.0f, 14, 
            net.minecraft.tags.BlockTags.create(new net.minecraft.resources.ResourceLocation("tinkerstweaks", "needs_cobalt_tool")),
            () -> net.minecraft.world.item.crafting.Ingredient.EMPTY);

    public static void init(IEventBus bus) {
        ITEMS.register(bus);
        BLOCKS.register(bus);
        FLUIDS.register(bus);
        FLUID_TYPES.register(bus);
        bus.addListener(RegistryHandler::addCreative);
    }

    public static void registerTiers() {
        net.minecraftforge.common.TierSortingRegistry.registerTier(TINKERS_FLINT, new net.minecraft.resources.ResourceLocation("tinkerstweaks", "flint"), java.util.List.of(new net.minecraft.resources.ResourceLocation("minecraft", "wood")), java.util.List.of(new net.minecraft.resources.ResourceLocation("minecraft", "stone")));
        net.minecraftforge.common.TierSortingRegistry.registerTier(TINKERS_TIN, new net.minecraft.resources.ResourceLocation("tinkerstweaks", "tin"), java.util.List.of(new net.minecraft.resources.ResourceLocation("minecraft", "iron")), java.util.List.of(new net.minecraft.resources.ResourceLocation("minecraft", "diamond")));
        net.minecraftforge.common.TierSortingRegistry.registerTier(TINKERS_COBALT, new net.minecraft.resources.ResourceLocation("tinkerstweaks", "cobalt"), java.util.List.of(new net.minecraft.resources.ResourceLocation("minecraft", "diamond")), java.util.List.of(new net.minecraft.resources.ResourceLocation("minecraft", "netherite")));
    }

    private static void addCreative(net.minecraftforge.event.BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.INGREDIENTS) {
            event.accept(ALUMITE_INGOT);
            event.accept(ALUMITE_NUGGET);
            event.accept(ALUMITE_BLOCK_ITEM);
            event.accept(MOLTEN_ALUMITE_BUCKET);
            event.accept(TETRA_BLADE_BLANK_CAST);
            event.accept(TETRA_HEAD_BLANK_CAST);
            event.accept(TETRA_HANDLE_BLANK_CAST);
            event.accept(ASSEMBLY_PART_CAST);
            event.accept(ASSEMBLY_PART_SAND_CAST);
            event.accept(ASSEMBLY_PART_RED_SAND_CAST);
            if (ASSEMBLY_PART.get() instanceof slimeknights.tconstruct.library.tools.part.IMaterialItem partItem) {
                partItem.addVariants(event::accept, "");
            }
        } else if (event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES || event.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(MOLTEN_ALUMITE_BUCKET);
            event.accept(ASSEMBLY_PART_CAST);
            event.accept(ASSEMBLY_PART_SAND_CAST);
            event.accept(ASSEMBLY_PART_RED_SAND_CAST);
            if (ASSEMBLY_PART.get() instanceof slimeknights.tconstruct.library.tools.part.IMaterialItem partItem) {
                partItem.addVariants(event::accept, "");
            }
        }

        String tabStr = event.getTabKey().location().toString();
        if (tabStr.contains("parts") || tabStr.contains("tconstruct") || tabStr.contains("tetra")) {
            if (ASSEMBLY_PART.get() instanceof slimeknights.tconstruct.library.tools.part.IMaterialItem partItem) {
                partItem.addVariants(event::accept, "");
            }
        }
    }
}
