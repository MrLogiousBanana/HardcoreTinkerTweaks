package com.tinkerstweaks.registry;

import com.tinkerstweaks.TetraTinkersTweaks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import slimeknights.tconstruct.library.utils.HarvestTiers;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class RegistryHandler {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TetraTinkersTweaks.MOD_ID);
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(TetraTinkersTweaks.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, TetraTinkersTweaks.MOD_ID);
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, TetraTinkersTweaks.MOD_ID);

    // Blocks
    public static final DeferredBlock<Block> ALUMITE_BLOCK = BLOCKS.register("alumite_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)));

    // Items
    public static final DeferredItem<Item> ALUMITE_INGOT = ITEMS.register("alumite_ingot",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<Item> ALUMITE_NUGGET = ITEMS.register("alumite_nugget",
            () -> new Item(new Item.Properties()));
    public static final DeferredItem<BlockItem> ALUMITE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("alumite_block", ALUMITE_BLOCK);

    // Fluids
    public static final DeferredHolder<FluidType, FluidType> MOLTEN_ALUMITE_TYPE = FLUID_TYPES.register("molten_alumite",
            () -> new FluidType(FluidType.Properties.create()
                    .descriptionId("fluid.tinkerstweaks.molten_alumite")
                    .fallDistanceModifier(0F)
                    .canExtinguish(false)
                    .canHydrate(false)
                    .motionScale(0.007D)
                    .temperature(1300)
                    .density(2000)
                    .viscosity(10000)
                    .lightLevel(10)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)) {
                @Override
                @SuppressWarnings("removal")
                public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
                    consumer.accept(new IClientFluidTypeExtensions() {
                        private static final ResourceLocation STILL_TEXTURE = ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "fluid/molten_alumite_still");
                        private static final ResourceLocation FLOWING_TEXTURE = ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "fluid/molten_alumite_flow");

                        @Override
                        public ResourceLocation getStillTexture() {
                            return STILL_TEXTURE;
                        }

                        @Override
                        public ResourceLocation getFlowingTexture() {
                            return FLOWING_TEXTURE;
                        }

                        @Override
                        public int getTintColor() {
                            return 0xFFFFFFFF;
                        }
                    });
                }
            });

    public static final DeferredHolder<Fluid, FlowingFluid> MOLTEN_ALUMITE_SOURCE = FLUIDS.register("molten_alumite",
            () -> new BaseFlowingFluid.Source(RegistryHandler.MOLTEN_ALUMITE_PROPERTIES));
    public static final DeferredHolder<Fluid, FlowingFluid> MOLTEN_ALUMITE_FLOWING = FLUIDS.register("flowing_molten_alumite",
            () -> new BaseFlowingFluid.Flowing(RegistryHandler.MOLTEN_ALUMITE_PROPERTIES));

    public static final DeferredBlock<LiquidBlock> MOLTEN_ALUMITE_BLOCK = BLOCKS.register("molten_alumite",
            () -> new LiquidBlock(MOLTEN_ALUMITE_SOURCE.get(), BlockBehaviour.Properties.of()
                    .replaceable()
                    .noCollission()
                    .strength(100.0F)
                    .pushReaction(PushReaction.DESTROY)
                    .noLootTable()
                    .liquid()
                    .sound(SoundType.EMPTY)));

    public static final DeferredItem<Item> MOLTEN_ALUMITE_BUCKET = ITEMS.register("molten_alumite_bucket",
            () -> new BucketItem(MOLTEN_ALUMITE_SOURCE.get(), new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private static final BaseFlowingFluid.Properties MOLTEN_ALUMITE_PROPERTIES = new BaseFlowingFluid.Properties(
            MOLTEN_ALUMITE_TYPE, MOLTEN_ALUMITE_SOURCE, MOLTEN_ALUMITE_FLOWING)
            .bucket(MOLTEN_ALUMITE_BUCKET)
            .block(MOLTEN_ALUMITE_BLOCK);

    // Custom tiers (1.21.1 uses incorrect_for_*_tool tags)
    public static final ResourceLocation FLINT_TIER_ID = ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "flint");
    public static final ResourceLocation TIN_TIER_ID = ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "tin");
    public static final ResourceLocation COBALT_TIER_ID = ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "cobalt");

    public static final Tier TINKERS_FLINT = new SimpleTier(
            BlockTags.create(ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "incorrect_for_flint_tool")),
            100, 4.0f, 1.0f, 10, () -> Ingredient.EMPTY);

    public static final Tier TINKERS_TIN = new SimpleTier(
            BlockTags.create(ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "incorrect_for_tin_tool")),
            250, 6.0f, 2.0f, 14, () -> Ingredient.EMPTY);

    public static final Tier TINKERS_COBALT = new SimpleTier(
            BlockTags.create(ResourceLocation.fromNamespaceAndPath(TetraTinkersTweaks.MOD_ID, "incorrect_for_cobalt_tool")),
            250, 6.0f, 2.0f, 14, () -> Ingredient.EMPTY);

    private static final Map<ResourceLocation, Tier> CUSTOM_TIERS_BY_ID = Map.of(
            FLINT_TIER_ID, TINKERS_FLINT,
            TIN_TIER_ID, TINKERS_TIN,
            COBALT_TIER_ID, TINKERS_COBALT
    );

    private static final Map<Tier, ResourceLocation> CUSTOM_IDS_BY_TIER = Map.of(
            TINKERS_FLINT, FLINT_TIER_ID,
            TINKERS_TIN, TIN_TIER_ID,
            TINKERS_COBALT, COBALT_TIER_ID
    );

    public static void init(IEventBus bus) {
        ITEMS.register(bus);
        BLOCKS.register(bus);
        FLUIDS.register(bus);
        FLUID_TYPES.register(bus);
        bus.addListener(RegistryHandler::addCreative);
    }

    public static void registerTiers() {
        // 1. Register custom tiers with Neo Tinkers' HarvestTiers lookup API
        try {
            HarvestTiers.registerLookup(CUSTOM_TIERS_BY_ID::get, CUSTOM_IDS_BY_TIER::get);
        } catch (LinkageError e) {
            TetraTinkersTweaks.LOGGER.warn("HarvestTiers.registerLookup unavailable in this Tinkers' build: {}", e.getMessage());
        }

        // 2. Optionally register custom tiers with Tetra 1.21.1 HarvestTierRegistry (if installed)
        try {
            Class<?> registryClass = Class.forName("se.mickelus.tetra.tools.HarvestTierRegistry");
            Method registerMethod = registryClass.getMethod("register", Tier.class, ResourceLocation.class, List.class, List.class);
            registerMethod.invoke(null, TINKERS_FLINT, FLINT_TIER_ID, List.of(Tiers.WOOD), List.of(Tiers.STONE));
            registerMethod.invoke(null, TINKERS_TIN, TIN_TIER_ID, List.of(Tiers.IRON), List.of(Tiers.DIAMOND));
            registerMethod.invoke(null, TINKERS_COBALT, COBALT_TIER_ID, List.of(Tiers.DIAMOND), List.of(Tiers.NETHERITE));
            TetraTinkersTweaks.LOGGER.info("Registered custom harvest tiers with Tetra HarvestTierRegistry");
        } catch (ClassNotFoundException ignored) {
            // Tetra is optional
        } catch (Exception e) {
            TetraTinkersTweaks.LOGGER.error("Failed to register custom harvest tiers with Tetra HarvestTierRegistry", e);
        }
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ALUMITE_INGOT);
            event.accept(ALUMITE_NUGGET);
            event.accept(ALUMITE_BLOCK_ITEM);
            event.accept(MOLTEN_ALUMITE_BUCKET);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES || event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(MOLTEN_ALUMITE_BUCKET);
        }
    }
}
