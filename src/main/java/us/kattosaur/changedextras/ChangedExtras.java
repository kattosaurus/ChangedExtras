package us.kattosaur.changedextras;
import net.minecraft.SharedConstants;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import us.kattosaur.changedextras.worldgen.feature.BlueStoneCrystalPatchFeature;
import us.kattosaur.changedextras.worldgen.feature.BlueStonePillarFeature;
import us.kattosaur.changedextras.worldgen.feature.BlueCaveCouchFeature;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import us.kattosaur.changedextras.block.*;
import us.kattosaur.changedextras.client.gui.PillBottleScreen;
import us.kattosaur.changedextras.client.renderer.FeralCatClientRenderer;
import us.kattosaur.changedextras.client.renderer.FeralCatRenderOverride;
import us.kattosaur.changedextras.client.renderer.ShadowHidePlayerRenderer;
import us.kattosaur.changedextras.client.renderer.accessory.BandagesRenderer;
import us.kattosaur.changedextras.client.renderer.accessory.DyeableClothingRenderer;
import us.kattosaur.changedextras.client.renderer.accessory.JammerHeadphonesRenderer;
import us.kattosaur.changedextras.client.renderer.accessory.KattoJacketRenderer;
import us.kattosaur.changedextras.client.event.ClientEventHandler;
import us.kattosaur.changedextras.client.particle.JackpotSmokeParticleProvider;
import us.kattosaur.changedextras.client.tracker.ClientShadowHideTracker;
import us.kattosaur.changedextras.common.ChangedExtrasGameRules;
import us.kattosaur.changedextras.common.spawn.ChangedExtrasSpawnController;
import us.kattosaur.changedextras.common.player.VariantAssignmentData;
import us.kattosaur.changedextras.compat.ChangedAddonCompat;
import us.kattosaur.changedextras.entity.ModEntities;
import us.kattosaur.changedextras.entity.ModEntityAttributes;
import us.kattosaur.changedextras.entity.ModTransfurVariants;
import us.kattosaur.changedextras.entity.beasts.ConeKatFemaleEntity;
import us.kattosaur.changedextras.entity.beasts.ConeKatMaleEntity;
import us.kattosaur.changedextras.entity.beasts.JammerEntity;
import us.kattosaur.changedextras.fluid.ModFluids;
import us.kattosaur.changedextras.init.ChangedExtrasAbilities;
import us.kattosaur.changedextras.init.ChangedExtrasEffects;
import us.kattosaur.changedextras.init.ChangedExtrasFacilityPieces;
import us.kattosaur.changedextras.init.ChangedExtrasMenus;
import us.kattosaur.changedextras.init.ChangedExtrasPaintings;
import us.kattosaur.changedextras.init.ChangedExtrasParticles;
import us.kattosaur.changedextras.init.ChangedExtrasSounds;
import us.kattosaur.changedextras.init.ChangedExtrasStructurePieceTypes;
import us.kattosaur.changedextras.init.ChangedExtrasStructureTypes;
import us.kattosaur.changedextras.init.InitCrTabs;
import us.kattosaur.changedextras.item.ArtistBrushItem;
import us.kattosaur.changedextras.item.ArtistSketchItem;
import us.kattosaur.changedextras.item.BandagesItem;
import us.kattosaur.changedextras.item.CatteBucketArmorItem;
import us.kattosaur.changedextras.item.ChangedExtrasGuideItem;
import us.kattosaur.changedextras.item.JammerHeadphonesItem;
import us.kattosaur.changedextras.item.KattoJacketItem;
import us.kattosaur.changedextras.item.LongSleeveShirt;
import us.kattosaur.changedextras.item.PaleTestItem;
import us.kattosaur.changedextras.item.PillBottleItem;
import us.kattosaur.changedextras.item.PillItem;
import us.kattosaur.changedextras.item.SterileSwabItem;
import us.kattosaur.changedextras.item.UsedVialItem;
import us.kattosaur.changedextras.network.ChangedExtrasNetwork;
import com.mojang.logging.LogUtils;
import net.ltxprogrammer.changed.client.RendererOverride;
import net.ltxprogrammer.changed.entity.variant.GenderedPair;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.item.LatexSyringe;
import net.ltxprogrammer.changed.item.Syringe;
import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.data.AccessorySlots;
import net.ltxprogrammer.changed.init.ChangedEntities;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;
import net.ltxprogrammer.changed.client.renderer.layers.AccessoryLayer;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

@Mod(ChangedExtras.MODID)
@SuppressWarnings("deprecation")
public class ChangedExtras {

    public static final Map<RegistryObject<? extends EntityType<? extends Mob>>, RegistryObject<ForgeSpawnEggItem>> SPAWN_EGGS = new LinkedHashMap<>();

    private static final String ICECREAM_STREAK_TAG = "changedextras.icecream_streak";
    private static final String ICECREAM_FLAVOR_TAG = "changedextras.icecream_flavor";
    // How many of the same flavor in a row it takes to transfur. Set to 1 to transfur on the first ice cream.
    private static final int ICECREAM_STREAK_NEEDED = 5;
    public static final String RECEIVED_STARTER_KIT_TAG = "changedextras.received_starter_kit";
    public static final String SPECIAL_CHOICE_MADE_TAG = "changedextras.special_choice_made";

    public record SpecialPlayerData(
            Supplier<? extends TransfurVariant<?>> variantSupplier,
            Supplier<? extends Item> syringeSupplier,
            String variantId,
            String displayName,
            Supplier<List<ItemStack>> extraItemsSupplier
    ) {
        public SpecialPlayerData(
                Supplier<? extends TransfurVariant<?>> variantSupplier,
                Supplier<? extends Item> syringeSupplier,
                String variantId,
                String displayName
        ) {
            this(variantSupplier, syringeSupplier, variantId, displayName, List::of);
        }
    }

    public static final UUID SPECIAL_PLAYER_UUID = UUID.fromString("70080b3e-8cf3-46f3-922e-7b3a32269935");
    public static final UUID JAMMER_PLAYER_UUID = UUID.fromString("28a686cf-a2e5-49a0-8420-3c4ca52d6b5c");
    public static final UUID HAKU_PLAYER_UUID = UUID.fromString("35ac8af6-bde9-4e50-babf-8b6369f5de54");
    public static final UUID THORNIII_PLAYER_UUID = UUID.fromString("4f03fec8-2d22-4fa3-8d54-1e22bb7784ba");
    public static final UUID FOXBEE_PLAYER_UUID = UUID.fromString("e8b881b0-b527-4bce-9a9e-4ef184f62db8");

    public static final Map<UUID, SpecialPlayerData> SPECIAL_PLAYERS = Map.of(
            SPECIAL_PLAYER_UUID, new SpecialPlayerData(ModTransfurVariants.KATT, () -> null, "latex_katto", "Katto"),
            JAMMER_PLAYER_UUID, new SpecialPlayerData(ModTransfurVariants.JAMMER, () -> null, "latex_jammer", "Latex Jammer"),
            HAKU_PLAYER_UUID, new SpecialPlayerData(ModTransfurVariants.LATEX_HAKU, () -> null, "latex_haku", "Latex Haku"),
            THORNIII_PLAYER_UUID, new SpecialPlayerData(ModTransfurVariants.LATEX_THORNIII, () -> null, "latex_thorniii", "Latex Thorniii"),
            FOXBEE_PLAYER_UUID, new SpecialPlayerData(ModTransfurVariants.FOX_BEE, () -> null, "fox_bee", "The Fox Bee")
    );

    /** Returns the configured form for this player, retaining any legacy starter-kit contents. */
    public static SpecialPlayerData getSpecialPlayerData(ServerPlayer player) {
        VariantAssignmentData.load(player.server);
        List<ResourceLocation> forms = VariantAssignmentData.getForms(player.getUUID());
        SpecialPlayerData legacy = SPECIAL_PLAYERS.get(player.getUUID());
        if (forms.isEmpty()) return legacy;

        ResourceLocation formId = forms.get(0);
        String name = legacy != null && forms.size() == 1
                ? legacy.displayName()
                : formId.getPath().replace('_', ' ');
        return new SpecialPlayerData(
                () -> VariantAssignmentData.resolve(player, player.getUUID()),
                legacy == null ? () -> null : legacy.syringeSupplier(),
                formId.toString(), name,
                legacy == null ? List::of : legacy.extraItemsSupplier());
    }

    public static final String MODID = "changedextras";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final int PROTO_BEE_PRIMARY = 0xF5CB42;
    private static final int PROTO_BEE_SECONDARY = 0x4D3029;
    private static final int FOX_BEE_PRIMARY = 0xFFE77E;
    private static final int FOX_BEE_SECONDARY = 0x5F531E;
    private static final int EXPERIMENT_PRIMARY = 0xF0BB8F;
    private static final int EXPERIMENT_SECONDARY = 0x000000;
    private static final int SCP_009_PRIMARY = 0xB51E2B;
    private static final int SCP_009_SECONDARY = 0x4A000E;
    private static final int LATEX_HAZZY_PRIMARY = 0xCD5452;
    private static final int LATEX_HAZZY_SECONDARY = 0xF6F7F7;
    private static final int LATEX_CATTE_PRIMARY = 0xF59842;
    private static final int LATEX_CATTE_SECONDARY = 0x9E5816;
    private static final int LATEX_HAKU_PRIMARY = 0xF0F0F0;
    private static final int LATEX_HAKU_SECONDARY = 0x8B0000;
    private static final int LATEX_THORNIII_PRIMARY = 0x0f0f0f;
    private static final int LATEX_THORNIII_SECONDARY = 0x8dc7ee;
    private static final int LATEX_CARNELINE_PRIMARY = 0x5C458C;
    private static final int LATEX_CARNELINE_SECONDARY = 0xFF075B;
    private static final int LATEX_PANTHER_PRIMARY = 0x14141C;
    private static final int LATEX_PANTHER_SECONDARY = 0xF2C400;
    private static final int LATEX_KAIJU_PRIMARY = 0x30376D;
    private static final int LATEX_KAIJU_SECONDARY = 0x80BEFF;
    private static final int MINT_CONEKAT_PRIMARY = 0xA7E6C1;
    private static final int MINT_CONEKAT_SECONDARY = 0x2E8B57;
    private static final int CHOCO_CONEKAT_PRIMARY = 0x8B5A2B;
    private static final int CHOCO_CONEKAT_SECONDARY = 0x3B2415;
    private static final int STRAWBERRY_CONEKAT_PRIMARY = 0xF7A8B8;
    private static final int STRAWBERRY_CONEKAT_SECONDARY = 0xC2185B;
    private static final int NEAPOLITAN_CONEKAT_PRIMARY = 0xF6C6A8;
    private static final int NEAPOLITAN_CONEKAT_SECONDARY = 0x8B5A2B;
    private static final int CONEKAT_PRIMARY = 0xE3D2BF;
    private static final int CONEKAT_MALE_SECONDARY = 0x5A3A2E;
    private static final int CONEKAT_FEMALE_SECONDARY = 0xC86A7B;
    private static final int ARTIST_PRIMARY = 0x5C6BC0;
    private static final int ARTIST_SECONDARY = 0xF5F5F5;
    private static final int JAMMER_PRIMARY = 0x36323E;
    private static final int JAMMER_SECONDARY = 0x797881;
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);
    public static final RegistryObject<Block> DOMAIN_BARRIER = BLOCKS.register("domain_barrier", () -> new DomainBarrierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).instrument(NoteBlockInstrument.HAT).strength(1800.0F, 3600000.0F).requiresCorrectToolForDrops().lightLevel(state -> 15).sound(SoundType.GLASS).noOcclusion().emissiveRendering((state, level, pos) -> true)));
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, MODID);
    public static final RegistryObject<Item> DOMAIN_BARRIER_ITEM = ITEMS.register("domain_barrier", () -> new BlockItem(DOMAIN_BARRIER.get(), new Item.Properties()));

    // Pure green (#00FF00) path marker used to lay out scenario routes for the Snep to follow.
    // Right-clicking a route marker toggles it as the start of the route.
    public static final RegistryObject<Block> ROUTE = BLOCKS.register("route", () -> new RouteBlock(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_GREEN)
            .strength(0.25F)
            .sound(SoundType.STONE)
    ));
    public static final RegistryObject<Item> ROUTE_ITEM = ITEMS.register("route", () -> new BlockItem(ROUTE.get(), new Item.Properties()));

    // Pure red (#FF0000) marker: the Snep walks to and stops on this block when the jackpot fails.
    public static final RegistryObject<Block> FAILED_ROUTE = BLOCKS.register("failed_route", () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_RED)
            .strength(0.25F)
            .sound(SoundType.STONE)
    ));
    public static final RegistryObject<Item> FAILED_ROUTE_ITEM = ITEMS.register("failed_route", () -> new BlockItem(FAILED_ROUTE.get(), new Item.Properties()));

    public static final RegistryObject<Block> ICECREAM_BLOCK =
            BLOCKS.register("icecream_block", () -> new Block(BlockBehaviour.Properties.of()
                            .mapColor(MapColor.STONE)
                            .sound(SoundType.SLIME_BLOCK)
                    )
            );

    public static final RegistryObject<Block> CATTE_BUCKET_BLOCK = BLOCKS.register("catte_bucket",
            () -> new CatteBucketBlock(BlockBehaviour.Properties.of()
                    .requiresCorrectToolForDrops()
            )
    );
    public static final RegistryObject<Block> SCP009_CRYSTAL = BLOCKS.register("scp009_crystal",
            () -> new Scp009CrystalBlock(BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.CHIME)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST)
                    .friction(0.99F)
                    .requiresCorrectToolForDrops()
            )
    );
    public static final RegistryObject<BlockEntityType<Scp009CrystalBlockEntity>> SCP009_CRYSTAL_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("scp009_crystal", () -> BlockEntityType.Builder
                    .of(Scp009CrystalBlockEntity::new, SCP009_CRYSTAL.get())
                    .build(null));

    public static final RegistryObject<Block> BLUE_STONE_BLOCK = BLOCKS.register("blue_stone",
            () -> new BlueStoneBlock(BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(1.5F)
                    .sound(SoundType.TUFF)
                    .requiresCorrectToolForDrops()
            )
    );

    public static final RegistryObject<Block> SCP009_CRYSTAL_SMALL = BLOCKS.register("scp009_crystal_small",
            () -> new Scp009CrystalSmallBlock(BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.CHIME)
                    .strength(1.5F)
                    .sound(SoundType.AMETHYST)
                    .friction(0.99F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
            )
    );

    public static final RegistryObject<Item> SCP009_CRYSTAL_SMALL_ITEM =
            ITEMS.register("scp009_crystal_small", () -> new BlockItem(SCP009_CRYSTAL_SMALL.get(), new Item.Properties()));
    public static final RegistryObject<Item> SCP009_CRYSTAL_ITEM =
            ITEMS.register("scp009_crystal", () -> new BlockItem(SCP009_CRYSTAL.get(), new Item.Properties()));

    public static final RegistryObject<Block> BLUE_STONE_CRYSTAL = BLOCKS.register("blue_stone_crystal",
            () -> new BlueStoneCrystalBlock(BlockBehaviour.Properties.of()
                    .instrument(NoteBlockInstrument.CHIME)
                    .strength(0.4F)
                    .sound(SoundType.AMETHYST)
                    .noOcclusion()
                    .lightLevel(state -> 15)
                    .emissiveRendering((state, level, pos) -> true)
                    .hasPostProcess((state, level, pos) -> true)
                    .randomTicks()
            )
    );
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> BLUE_STONE_CRYSTAL_PATCH =
            FEATURES.register("blue_stone_crystal_patch", () -> new BlueStoneCrystalPatchFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> BLUE_STONE_PILLAR =
            FEATURES.register("blue_stone_pillar", () -> new BlueStonePillarFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> BLUE_CAVE_COUCH =
            FEATURES.register("blue_cave_couch", () -> new BlueCaveCouchFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<Item> BLUE_STONE_ITEM =
            ITEMS.register("blue_stone", () -> new BlockItem(BLUE_STONE_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> BLUE_STONE_CRYSTAL_ITEM =
            ITEMS.register("blue_stone_crystal", () -> new BlockItem(BLUE_STONE_CRYSTAL.get(), new Item.Properties()));
    public static final RegistryObject<Item> STRANGE_CRYSTAL_SHARD =
            ITEMS.register("strange_crystal_shard", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ICECREAM_BLOCK_ITEM =
            ITEMS.register("icecream_block", () -> new BlockItem(ICECREAM_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Block> JAMMER_HEADPHONES_BLOCK =
            BLOCKS.register("jammer_headphones", () -> new JammerHeadphonesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .noOcclusion()
                    .strength(0.4F)));
    public static final RegistryObject<Item> ICECREAM_ITEM =
            ITEMS.register("icecream", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(5).saturationMod(0.6f).build())));
    public static final RegistryObject<Item> PINK_ICECREAM_ITEM =
            ITEMS.register("pink_icecream", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(5).saturationMod(0.6f).build())));
    public static final RegistryObject<Item> MINT_ICECREAM_ITEM =
            ITEMS.register("mint_icecream", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(5).saturationMod(0.6f).build())));
    public static final RegistryObject<Item> CHOCO_ICECREAM_ITEM =
            ITEMS.register("choco_icecream", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(5).saturationMod(0.6f).build())));
    public static final RegistryObject<Item> STRAWBERRY_ICECREAM_ITEM =
            ITEMS.register("strawberry_icecream", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(5).saturationMod(0.6f).build())));
    public static final RegistryObject<Item> NEAPOLITAN_ICECREAM_ITEM =
            ITEMS.register("neapolitan_icecream", () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .alwaysEat().nutrition(5).saturationMod(0.6f).build())));

    public static final RegistryObject<LatexSyringe> CONEKAT_MALE_SYRINGE =
            ITEMS.register("conekat_male_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> CONEKAT_FEMALE_SYRINGE =
            ITEMS.register("conekat_female_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> WHITE_CAT_SYRINGE =
            ITEMS.register("white_cat_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> ARTIST_SYRINGE =
            ITEMS.register("artist_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<LatexSyringe> PROTO_BEE_SYRINGE =
            ITEMS.register("proto_bee_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> FOX_BEE_SYRINGE =
            ITEMS.register("fox_bee_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> EXPERIMENT_SYRINGE =
            ITEMS.register("experiment_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> SCP_009_SYRINGE =
            ITEMS.register("scp_009_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_HAZZY_SYRINGE =
            ITEMS.register("latex_hazzy_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_CATTE_SYRINGE =
            ITEMS.register("latex_catte_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_HAKU_SYRINGE =
            ITEMS.register("latex_haku_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_THORNIII_SYRINGE =
            ITEMS.register("latex_thorniii_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_CARNELINE_SYRINGE =
            ITEMS.register("latex_carneline_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_PANTHER_SYRINGE =
            ITEMS.register("latex_panther_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> LATEX_KAIJU_SYRINGE =
            ITEMS.register("latex_kaiju_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> MINT_CONEKAT_MALE_SYRINGE =
            ITEMS.register("mint_conekat_male_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> MINT_CONEKAT_FEMALE_SYRINGE =
            ITEMS.register("mint_conekat_female_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> CHOCO_CONEKAT_MALE_SYRINGE =
            ITEMS.register("choco_conekat_male_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> CHOCO_CONEKAT_FEMALE_SYRINGE =
            ITEMS.register("choco_conekat_female_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> STRAWBERRY_CONEKAT_MALE_SYRINGE =
            ITEMS.register("strawberry_conekat_male_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> STRAWBERRY_CONEKAT_FEMALE_SYRINGE =
            ITEMS.register("strawberry_conekat_female_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> NEAPOLITAN_CONEKAT_MALE_SYRINGE =
            ITEMS.register("neapolitan_conekat_male_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<LatexSyringe> NEAPOLITAN_CONEKAT_FEMALE_SYRINGE =
            ITEMS.register("neapolitan_conekat_female_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> THE_PALETTE =
            ITEMS.register("the_palette", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> ARTIST_BRUSH =
            ITEMS.register("artist_brush", () -> new ArtistBrushItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> STERILE_SWAB =
            ITEMS.register("sterile_swab", () -> new SterileSwabItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> USED_SWAB =
            ITEMS.register("used_swab", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FLASK_OF_TEARS =
            ITEMS.register("flask_of_tears", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CHANGED_EXTRAS_GUIDE =
            ITEMS.register("changed_extras_guide", () -> new ChangedExtrasGuideItem(new Item.Properties()));
    public static final RegistryObject<Item> VIAL =
            ITEMS.register("vial", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> USED_VIAL =
            ITEMS.register("used_vial", () -> new UsedVialItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> PROCESSED_VIAL =
            ITEMS.register("processed_vial", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> CONTROL_MICROCHIP =
            ITEMS.register("control_microchip", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> PALE_TEST =
            ITEMS.register("pale_test", () -> new PaleTestItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CATTE_BUCKET =
            ITEMS.register("catte_bucket", () -> new CatteBucketArmorItem(new Item.Properties().stacksTo(1)));

    // Medicines
    public static final RegistryObject<Item> HYDROXYUREA =
            ITEMS.register("hydroxyurea", () -> new PillItem(
                    new Item.Properties(),
                    12000,
                    "changedextras.last_hydroxyurea",
                    "0.5 Minecraft days (10 minutes)",
                    () -> List.of(
                            new MobEffectInstance(ChangedExtrasEffects.MEDICATED.get(), 12000, 0),
                            new MobEffectInstance(MobEffects.WEAKNESS, 12000, 0)
                    ),
                    List.of("Medicated (10:00) - Slows Pale Virus progress", "Weakness I (10:00)"),
                    () -> List.of(
                            new MobEffectInstance(MobEffects.WEAKNESS, 6000, 2),
                            new MobEffectInstance(MobEffects.POISON, 100, 0)
                    ),
                    List.of("Weakness III (5:00)", "Poison I (0:05)")
            ));

    public static final RegistryObject<Item> CRIZANLIZUMAB =
            ITEMS.register("crizanlizumab", () -> new PillItem(
                    new Item.Properties(),
                    12000,
                    "changedextras.last_crizanlizumab",
                    "0.5 Minecraft days (10 minutes)",
                    () -> List.of(
                            new MobEffectInstance(ChangedExtrasEffects.VASCULAR_FLOW.get(), 12000, 0)
                    ),
                    List.of("Vascular Flow (10:00) - Prevents Pale Virus damage"),
                    () -> List.of(
                            new MobEffectInstance(ChangedExtrasEffects.HYPOXIA.get(), 6000, 0)
                    ),
                    List.of("Hypoxemia (5:00) - Weakness II, Slowness II, 50% Poison damage")
            ));

    public static final RegistryObject<Item> VOXELOTOR =
            ITEMS.register("voxelotor", () -> new PillItem(
                    new Item.Properties(),
                    24000,
                    "changedextras.last_voxelotor",
                    "1.0 Minecraft day (20 minutes)",
                    () -> List.of(
                            new MobEffectInstance(ChangedExtrasEffects.OXYGENATED.get(), 18000, 0)
                    ),
                    List.of("Oxygenated (15:00) - Prevents Pale Virus damage"),
                    () -> List.of(
                            new MobEffectInstance(ChangedExtrasEffects.HYPOXIA.get(), 6000, 0)
                    ),
                    List.of("Hypoxemia (5:00) - Weakness II, Slowness II, 50% Poison damage")
            ));

    public static final RegistryObject<Item> PILL_BOTTLE =
            ITEMS.register("pill_bottle", () -> new PillBottleItem(new Item.Properties()));

    public static final RegistryObject<LatexSyringe> KATT_SYRINGE =
            ITEMS.register("katt_syringe", () -> new LatexSyringe(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<ForgeSpawnEggItem> CONEKAT_MALE_SPAWN_EGG =
            registerSpawnEgg("conekat_male_spawn_egg", ModEntities.CONEKAT_MALE, CONEKAT_PRIMARY, CONEKAT_MALE_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> CONEKAT_FEMALE_SPAWN_EGG =
            registerSpawnEgg("conekat_female_spawn_egg", ModEntities.CONEKAT_FEMALE, CONEKAT_PRIMARY, CONEKAT_FEMALE_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> MINT_CONEKAT_MALE_SPAWN_EGG =
            registerSpawnEgg("mint_conekat_male_spawn_egg", ModEntities.MINT_CONEKAT_MALE, MINT_CONEKAT_PRIMARY, MINT_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> MINT_CONEKAT_FEMALE_SPAWN_EGG =
            registerSpawnEgg("mint_conekat_female_spawn_egg", ModEntities.MINT_CONEKAT_FEMALE, MINT_CONEKAT_PRIMARY, MINT_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> CHOCO_CONEKAT_MALE_SPAWN_EGG =
            registerSpawnEgg("choco_conekat_male_spawn_egg", ModEntities.CHOCO_CONEKAT_MALE, CHOCO_CONEKAT_PRIMARY, CHOCO_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> CHOCO_CONEKAT_FEMALE_SPAWN_EGG =
            registerSpawnEgg("choco_conekat_female_spawn_egg", ModEntities.CHOCO_CONEKAT_FEMALE, CHOCO_CONEKAT_PRIMARY, CHOCO_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> STRAWBERRY_CONEKAT_MALE_SPAWN_EGG =
            registerSpawnEgg("strawberry_conekat_male_spawn_egg", ModEntities.STRAWBERRY_CONEKAT_MALE, STRAWBERRY_CONEKAT_PRIMARY, STRAWBERRY_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> STRAWBERRY_CONEKAT_FEMALE_SPAWN_EGG =
            registerSpawnEgg("strawberry_conekat_female_spawn_egg", ModEntities.STRAWBERRY_CONEKAT_FEMALE, STRAWBERRY_CONEKAT_PRIMARY, STRAWBERRY_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> NEAPOLITAN_CONEKAT_MALE_SPAWN_EGG =
            registerSpawnEgg("neapolitan_conekat_male_spawn_egg", ModEntities.NEAPOLITAN_CONEKAT_MALE, NEAPOLITAN_CONEKAT_PRIMARY, NEAPOLITAN_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> NEAPOLITAN_CONEKAT_FEMALE_SPAWN_EGG =
            registerSpawnEgg("neapolitan_conekat_female_spawn_egg", ModEntities.NEAPOLITAN_CONEKAT_FEMALE, NEAPOLITAN_CONEKAT_PRIMARY, NEAPOLITAN_CONEKAT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> WHITE_CAT_SPAWN_EGG =
            registerSpawnEgg("white_cat_spawn_egg", ModEntities.WHITE_CAT, 0xF6F3F3, 0xF1CF6E);
    public static final RegistryObject<ForgeSpawnEggItem> LATEX_THORNIII_SPAWN_EGG =
            registerSpawnEgg("latex_thorniii_spawn_egg", ModEntities.LATEX_THORNIII, LATEX_THORNIII_PRIMARY, LATEX_THORNIII_SECONDARY);
    public static final RegistryObject<Item> ARTIST_SPAWN_EGG =
            ITEMS.register("sketch",
                    () -> new ArtistSketchItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> LONG_SLEEVE_SHIRT = ITEMS.register("long_sleeve_shirt",
            () -> new LongSleeveShirt());
    public static final RegistryObject<Item> JAMMER_HEADPHONES = ITEMS.register("jammer_headphones",
            () -> new JammerHeadphonesItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> KATTO_JACKET = ITEMS.register("katto_jacket",
            KattoJacketItem::new);
    public static final RegistryObject<Item> BANDAGES = ITEMS.register("bandages",
            BandagesItem::new);

    public static final RegistryObject<ForgeSpawnEggItem> KATT_SPAWN_EGG =
            registerSpawnEgg("katt_spawn_egg", ModEntities.KATT, 0xFFFFFF, 0xF0F0F0);
    public static final RegistryObject<ForgeSpawnEggItem> JAMMER_SPAWN_EGG =
            registerSpawnEgg("jammer_spawn_egg", ModEntities.JAMMER, JAMMER_PRIMARY, JAMMER_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> PROTO_BEE_SPAWN_EGG =
            registerSpawnEgg("proto_bee_spawn_egg", ModEntities.PROTO_BEE, PROTO_BEE_PRIMARY, PROTO_BEE_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> FOX_BEE_SPAWN_EGG =
            registerSpawnEgg("fox_bee_spawn_egg", ModEntities.FOX_BEE, FOX_BEE_PRIMARY, FOX_BEE_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> EXPERIMENT_SPAWN_EGG =
            registerSpawnEgg("experiment_spawn_egg", ModEntities.EXPERIMENT, EXPERIMENT_PRIMARY, EXPERIMENT_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> ARTIST_MOB_SPAWN_EGG =
            registerSpawnEgg("artist_spawn_egg", ModEntities.ARTIST, ARTIST_PRIMARY, ARTIST_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> SCP_009_SPAWN_EGG =
            registerSpawnEgg("scp_009_spawn_egg", ModEntities.SCP_009, SCP_009_PRIMARY, SCP_009_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> LATEX_HAZZY_SPAWN_EGG =
            registerSpawnEgg("latex_hazzy_spawn_egg", ModEntities.LATEX_HAZZY, LATEX_HAZZY_PRIMARY, LATEX_HAZZY_SECONDARY);

    public static final RegistryObject<ForgeSpawnEggItem> LATEX_CATTE_SPAWN_EGG =
            registerSpawnEgg("latex_catte_spawn_egg", ModEntities.LATEX_CATTE, LATEX_CATTE_PRIMARY, LATEX_CATTE_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> LATEX_HAKU_SPAWN_EGG =
            registerSpawnEgg("latex_haku_spawn_egg", ModEntities.LATEX_HAKU, LATEX_HAKU_PRIMARY, LATEX_HAKU_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> LATEX_CARNELINE_SPAWN_EGG =
            registerSpawnEgg("latex_carneline_spawn_egg", ModEntities.LATEX_CARNELINE, LATEX_CARNELINE_PRIMARY, LATEX_CARNELINE_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> LATEX_PANTHER_SPAWN_EGG =
            registerSpawnEgg("latex_panther_spawn_egg", ModEntities.LATEX_PANTHER, LATEX_PANTHER_PRIMARY, LATEX_PANTHER_SECONDARY);
    public static final RegistryObject<ForgeSpawnEggItem> LATEX_KAIJU_SPAWN_EGG =
            registerSpawnEgg("latex_kaiju_spawn_egg", ModEntities.LATEX_KAIJU, LATEX_KAIJU_PRIMARY, LATEX_KAIJU_SECONDARY);

    private static RegistryObject<ForgeSpawnEggItem> registerSpawnEgg(
            String name,
            RegistryObject<? extends EntityType<? extends Mob>> entityType,
            int primaryColor,
            int secondaryColor
    ) {
        RegistryObject<ForgeSpawnEggItem> spawnEgg = ITEMS.register(name,
                () -> new ForgeSpawnEggItem(entityType, primaryColor, secondaryColor, new Item.Properties()));
        SPAWN_EGGS.put(entityType, spawnEgg);
        return spawnEgg;
    }

    public ChangedExtras(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ChangedExtrasFacilityPieces::gatherFacilityPieces);
        modEventBus.addListener(ModEntityAttributes::registerEntityAttributes);
        BLOCKS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        ITEMS.register(modEventBus);
        FEATURES.register(modEventBus);
        ModFluids.FLUID_TYPES.register(modEventBus);
        ModFluids.FLUIDS.register(modEventBus);
        ChangedExtrasEffects.REGISTRY.register(modEventBus);
        ChangedExtrasMenus.REGISTRY.register(modEventBus);
        InitCrTabs.CT_TAB_REGISTRY.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(this);
        modEventBus.addListener(this::addCreative);
        context.registerConfig(ModConfig.Type.CLIENT, Config.CLIENT_SPEC);
        context.registerConfig(ModConfig.Type.SERVER, Config.SERVER_SPEC);

        ModEntities.REGISTRY.register(modEventBus);
        ModTransfurVariants.REGISTRY.register(modEventBus);
        ChangedExtrasAbilities.REGISTRY.register(modEventBus);
        ChangedExtrasPaintings.REGISTRY.register(modEventBus);
        ChangedExtrasSounds.REGISTRY.register(modEventBus);
        ChangedExtrasParticles.REGISTRY.register(modEventBus);
        ChangedExtrasStructureTypes.REGISTRY.register(modEventBus);
        ChangedExtrasStructurePieceTypes.REGISTRY.register(modEventBus);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("[Changed Extras] Starting common setup...");

        // --- Compat & core systems (safe to run immediately) ---
        ChangedAddonCompat.registerPatListener();
        ChangedExtrasGameRules.bootstrap();
        ChangedExtrasNetwork.register();

        // --- Thread-sensitive registrations (run on the main thread) ---
        event.enqueueWork(() -> {
            ChangedExtras.registerTransfurColors();
            ChangedExtrasSpawnController.registerSpawnPlacements();
            LOGGER.debug("[Changed Extras] Transfur colors and spawn placements registered successfully.");
        });

        LOGGER.info("[Changed Extras] Common setup complete. Loaded in!");
    }

    private static void registerTransfurColors() {
        registerEntityColor("proto_bee", PROTO_BEE_PRIMARY, PROTO_BEE_SECONDARY);
        registerEntityColor("fox_bee", FOX_BEE_PRIMARY, FOX_BEE_SECONDARY);
        registerEntityColor("experiment", EXPERIMENT_PRIMARY, EXPERIMENT_SECONDARY);
        registerEntityColor("scp_009", SCP_009_PRIMARY, SCP_009_SECONDARY);
        registerEntityColor("latex_hazzy", LATEX_HAZZY_PRIMARY, LATEX_HAZZY_SECONDARY);
        registerEntityColor("latex_catte", LATEX_CATTE_PRIMARY, LATEX_CATTE_SECONDARY);
        registerEntityColor("latex_haku", LATEX_HAKU_PRIMARY, LATEX_HAKU_SECONDARY);
        registerEntityColor("latex_thorniii", LATEX_THORNIII_PRIMARY, LATEX_THORNIII_SECONDARY);
        registerEntityColor("latex_carneline", LATEX_CARNELINE_PRIMARY, LATEX_CARNELINE_SECONDARY);
        registerEntityColor("latex_panther", LATEX_PANTHER_PRIMARY, LATEX_PANTHER_SECONDARY);
        registerEntityColor("latex_kaiju", LATEX_KAIJU_PRIMARY, LATEX_KAIJU_SECONDARY);

        // Entities below use their registry IDs directly, so the colors always match the real entity names.
        registerEntityColor(ModEntities.CONEKAT_MALE, CONEKAT_PRIMARY, CONEKAT_MALE_SECONDARY);
        registerEntityColor(ModEntities.CONEKAT_FEMALE, CONEKAT_PRIMARY, CONEKAT_FEMALE_SECONDARY);
        registerEntityColor(ModEntities.MINT_CONEKAT_MALE, MINT_CONEKAT_PRIMARY, MINT_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.MINT_CONEKAT_FEMALE, MINT_CONEKAT_PRIMARY, MINT_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.CHOCO_CONEKAT_MALE, CHOCO_CONEKAT_PRIMARY, CHOCO_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.CHOCO_CONEKAT_FEMALE, CHOCO_CONEKAT_PRIMARY, CHOCO_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.STRAWBERRY_CONEKAT_MALE, STRAWBERRY_CONEKAT_PRIMARY, STRAWBERRY_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.STRAWBERRY_CONEKAT_FEMALE, STRAWBERRY_CONEKAT_PRIMARY, STRAWBERRY_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.NEAPOLITAN_CONEKAT_MALE, NEAPOLITAN_CONEKAT_PRIMARY, NEAPOLITAN_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.NEAPOLITAN_CONEKAT_FEMALE, NEAPOLITAN_CONEKAT_PRIMARY, NEAPOLITAN_CONEKAT_SECONDARY);
        registerEntityColor(ModEntities.ARTIST, ARTIST_PRIMARY, ARTIST_SECONDARY);
        registerEntityColor(ModEntities.JAMMER, JAMMER_PRIMARY, JAMMER_SECONDARY);
    }

    private static void registerEntityColor(String entityId, int primaryColor, int secondaryColor) {
        ChangedEntities.registerEntityColor(ResourceLocation.fromNamespaceAndPath(MODID, entityId), primaryColor, secondaryColor);
    }

    private static void registerEntityColor(RegistryObject<? extends EntityType<?>> entity, int primaryColor, int secondaryColor) {
        ChangedEntities.registerEntityColor(entity.getId(), primaryColor, secondaryColor);
    }

    public static ItemStack createVariantSyringeStack(Item syringeItem, String variantId) {
        ResourceLocation id = ResourceLocation.tryParse(variantId);
        if (id == null) id = ResourceLocation.fromNamespaceAndPath(MODID, variantId);
        return Syringe.setPureVariant(
                new ItemStack(syringeItem),
                id);
    }

    public static void ensureKattoJacket(ServerPlayer player) {
        if (player == null || !SPECIAL_PLAYER_UUID.equals(player.getUUID())) return;
        if (KATTO_JACKET == null || !KATTO_JACKET.isPresent()) return;

        Item jacketItem = KATTO_JACKET.get();

        // Don't auto-equip into accessory slots during login/save-sensitive flows;
        // give it to inventory if missing so it can be worn manually in the normal torso/upper-body slot.
        boolean hasJacket = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(jacketItem)) {
                hasJacket = true;
                break;
            }
        }
        if (!hasJacket) {
            // Check accessory slots without modifying them
            var slotsOpt = AccessorySlots.getForEntity(player);
            if (slotsOpt.isPresent()) {
                for (AccessorySlotType slotType : slotsOpt.get().getOrderedSlots()) {
                    ItemStack existing = slotsOpt.get().getItem(slotType).orElse(ItemStack.EMPTY);
                    if (!existing.isEmpty() && existing.is(jacketItem)) {
                        return;
                    }
                }
            }

            ItemStack stack = new ItemStack(jacketItem);
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ICECREAM_BLOCK_ITEM.get());
            event.accept(SCP009_CRYSTAL_ITEM.get());
            event.accept(BLUE_STONE_CRYSTAL_ITEM.get());
            event.accept(JAMMER_HEADPHONES.get());
            event.accept(ROUTE_ITEM.get());
            event.accept(FAILED_ROUTE_ITEM.get());
        } else if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ICECREAM_ITEM.get());
            event.accept(PINK_ICECREAM_ITEM.get());
            event.accept(MINT_ICECREAM_ITEM.get());
            event.accept(CHOCO_ICECREAM_ITEM.get());
            event.accept(STRAWBERRY_ICECREAM_ITEM.get());
            event.accept(NEAPOLITAN_ICECREAM_ITEM.get());
            event.accept(HYDROXYUREA.get());
            event.accept(CRIZANLIZUMAB.get());
            event.accept(VOXELOTOR.get());
        } else if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(THE_PALETTE.get());
            event.accept(STERILE_SWAB.get());
            event.accept(USED_SWAB.get());
            event.accept(VIAL.get());
            event.accept(USED_VIAL.get());
            event.accept(PROCESSED_VIAL.get());
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ARTIST_BRUSH.get());
            event.accept(PALE_TEST.get());
            event.accept(PILL_BOTTLE.get());
            event.accept(HYDROXYUREA.get());
            event.accept(CRIZANLIZUMAB.get());
            event.accept(VOXELOTOR.get());
            event.accept(CATTE_BUCKET.get());
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        final String modVersion = getModVersion(MODID);
        final String changed = getModVersion("changed");
        final String addonPlus = getModVersion("changed_addon");

        logLine("=====================================================");
        logLine(" CHANGED EXTRAS v" + modVersion);
        logLine("=====================================================");

        // --- Requirements ---
        logLine(" REQUIREMENTS");
        logLine("  - Changed Minecraft Mod  0.16.0+   (found: " + changed + ")");
        logLine("  - Changed Addon Plus     2.9.9+    (found: " + addonPlus + ")");
        if (changed.equals("NOT FOUND") || addonPlus.equals("NOT FOUND")) {
            LOGGER.warn("  ! A required mod is missing. Changed Extras may");
            LOGGER.warn("    crash or not work correctly.");
        }
        logLine("");

        // --- Environment (useful for support requests) ---
        logLine(" ENVIRONMENT");
        logLine("  - Minecraft: " + event.getServer().getServerVersion());
        logLine("  - Java:      " + System.getProperty("java.version"));
        logLine("  - Dedicated: " + event.getServer().isDedicatedServer());
        logLine("  - Config:    " + FMLPaths.CONFIGDIR.get());
        logLine("");

        // --- Server owner notes ---
        logLine(" SERVER OWNER NOTES");
        logLine("  - Clients must have the same mod versions as the");
        logLine("    server, including both required mods.");
        logLine("  - Back up your world before updating the mod.");
        logLine("  - Edit configs while the server is stopped.");
        logLine("  - When asking for help, include this log and the");
        logLine("    versions listed above.");
        logLine("");

        // --- Support & links ---
        logLine(" SUPPORT");
        logLine("  - Discord: https://kattosaur.us/discord");
        logLine("  - Katto says hi! Come hang out and share feedback!");
        logLine("=====================================================");
    }

    private static String getModVersion(String modId) {
        return ModList.get()
                .getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().toString())
                .orElse("NOT FOUND");
    }

    private static void logLine(String message) {
        LOGGER.info(message);
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        SpecialPlayerData specialData = getSpecialPlayerData(player);
        if (specialData == null) return;

        CompoundTag data = player.getPersistentData();

        // 1. Give starter items on first join (not on respawn)
        if (!data.getBoolean(RECEIVED_STARTER_KIT_TAG)) {
            if (specialData.syringeSupplier() != null && specialData.syringeSupplier().get() != null) {
                ItemStack starterSyringe = createVariantSyringeStack(specialData.syringeSupplier().get(), specialData.variantId());
                if (!player.getInventory().add(starterSyringe)) {
                    player.drop(starterSyringe, false);
                }
            }
            if (specialData.extraItemsSupplier() != null) {
                for (ItemStack extraStack : specialData.extraItemsSupplier().get()) {
                    if (!player.getInventory().add(extraStack.copy())) {
                        player.drop(extraStack.copy(), false);
                    }
                }
            }
            data.putBoolean(RECEIVED_STARTER_KIT_TAG, true);
        }

        // 2. Prompt if they haven't made their choice yet
        if (!data.getBoolean(SPECIAL_CHOICE_MADE_TAG)) {
            us.kattosaur.changedextras.common.player.VariantAssignmentHandler.openChoiceScreen(player);
        }

        // 3. Katto prompt person gets the jacket by default when they are Latex Katto
        if (SPECIAL_PLAYER_UUID.equals(player.getUUID())) {
            player.server.execute(() -> {
                var variant = ProcessTransfur.getPlayerTransfurVariant(player);
                if (variant != null && variant.getParent() == ModTransfurVariants.KATT.get()) {
                    ensureKattoJacket(player);
                }
            });
        }
    }

    @SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        CompoundTag newData = event.getEntity().getPersistentData();
        if (oldData.contains(RECEIVED_STARTER_KIT_TAG)) {
            newData.putBoolean(RECEIVED_STARTER_KIT_TAG, oldData.getBoolean(RECEIVED_STARTER_KIT_TAG));
        }
        if (oldData.contains(SPECIAL_CHOICE_MADE_TAG)) {
            newData.putBoolean(SPECIAL_CHOICE_MADE_TAG, oldData.getBoolean(SPECIAL_CHOICE_MADE_TAG));
        }
        if (oldData.contains(JammerEntity.VIP_TAG)) {
            newData.putBoolean(JammerEntity.VIP_TAG, oldData.getBoolean(JammerEntity.VIP_TAG));
        }
        if (oldData.contains("changedextras.last_hydroxyurea")) {
            newData.putLong("changedextras.last_hydroxyurea", oldData.getLong("changedextras.last_hydroxyurea"));
        }
        if (oldData.contains("changedextras.last_crizanlizumab")) {
            newData.putLong("changedextras.last_crizanlizumab", oldData.getLong("changedextras.last_crizanlizumab"));
        }
        if (oldData.contains("changedextras.last_voxelotor")) {
            newData.putLong("changedextras.last_voxelotor", oldData.getLong("changedextras.last_voxelotor"));
        }
    }

    public static void sendTransfurPrompt(ServerPlayer player, SpecialPlayerData specialData) {
        us.kattosaur.changedextras.common.player.VariantAssignmentHandler.openChoiceScreen(player);
    }

    @SubscribeEvent
    public void onItemUseStart(LivingEntityUseItemEvent.Start event) {
        ItemStack stack = event.getItem();

        if (stack.is(KATT_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_katto"));
        }

        // Standard variant forcing for other syringes
        if (stack.is(WHITE_CAT_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_white_cat"));
        } else if (stack.is(ARTIST_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_artist"));
        } else if (stack.is(PROTO_BEE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "proto_bee"));
        } else if (stack.is(FOX_BEE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "fox_bee"));
        } else if (stack.is(EXPERIMENT_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "experiment"));
        } else if (stack.is(SCP_009_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "scp_009"));
        } else if (stack.is(LATEX_HAZZY_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_hazzy"));
        } else if (stack.is(LATEX_CATTE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_catte"));
        } else if (stack.is(LATEX_HAKU_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_haku"));
        } else if (stack.is(LATEX_THORNIII_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_thorniii"));
        } else if (stack.is(CONEKAT_MALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "conekat/male"));
        } else if (stack.is(CONEKAT_FEMALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "conekat/female"));
        } else if (stack.is(MINT_CONEKAT_MALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "mint_conekat/male"));
        } else if (stack.is(MINT_CONEKAT_FEMALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "mint_conekat/female"));
        } else if (stack.is(CHOCO_CONEKAT_MALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "choco_conekat/male"));
        } else if (stack.is(CHOCO_CONEKAT_FEMALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "choco_conekat/female"));
        } else if (stack.is(STRAWBERRY_CONEKAT_MALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "strawberry_conekat/male"));
        } else if (stack.is(STRAWBERRY_CONEKAT_FEMALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "strawberry_conekat/female"));
        } else if (stack.is(NEAPOLITAN_CONEKAT_MALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "neapolitan_conekat/male"));
        } else if (stack.is(NEAPOLITAN_CONEKAT_FEMALE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "neapolitan_conekat/female"));
        } else if (stack.is(LATEX_CARNELINE_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_carneline"));
        } else if (stack.is(LATEX_PANTHER_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_panther"));
        } else if (stack.is(LATEX_KAIJU_SYRINGE.get())) {
            Syringe.setPureVariant(stack, ResourceLocation.fromNamespaceAndPath(MODID, "latex_kaiju"));
        }
    }

    /**
     * Returns the conekat pair that matches the given ice cream, or null if the item
     * is not a transfurring ice cream (pink ice cream is intentionally not listed: it is safe).
     */
    private static GenderedPair<ConeKatMaleEntity, ConeKatFemaleEntity> getConekatPairFor(ItemStack stack) {
        if (stack.is(ICECREAM_ITEM.get())) return ModTransfurVariants.CONEKATS;
        if (stack.is(MINT_ICECREAM_ITEM.get())) return ModTransfurVariants.MINT_CONEKATS;
        if (stack.is(CHOCO_ICECREAM_ITEM.get())) return ModTransfurVariants.CHOCO_CONEKATS;
        if (stack.is(STRAWBERRY_ICECREAM_ITEM.get())) return ModTransfurVariants.STRAWBERRY_CONEKATS;
        if (stack.is(NEAPOLITAN_ICECREAM_ITEM.get())) return ModTransfurVariants.NEAPOLITAN_CONEKATS;
        return null;
    }

    @SubscribeEvent
    public void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        LivingEntity livingEntity = event.getEntity();
        if (!(livingEntity instanceof ServerPlayer player)) {
            return;
        }

        ItemStack stack = event.getItem();
        if (!stack.isEdible()) {
            return;
        }

        // Pink ice cream is safe: it never transfurs and doesn't touch the streak
        if (stack.is(PINK_ICECREAM_ITEM.get())) {
            return;
        }

        CompoundTag data = player.getPersistentData();
        GenderedPair<ConeKatMaleEntity, ConeKatFemaleEntity> pair = getConekatPairFor(stack);

        // Not a transfurring ice cream: reset the streak
        if (pair == null) {
            data.putInt(ICECREAM_STREAK_TAG, 0);
            data.remove(ICECREAM_FLAVOR_TAG);
            return;
        }

        // Already transfurred: no progress
        if (ProcessTransfur.isPlayerTransfurred(player)) {
            data.putInt(ICECREAM_STREAK_TAG, 0);
            data.remove(ICECREAM_FLAVOR_TAG);
            return;
        }

        String flavor = ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
        int streak = flavor.equals(data.getString(ICECREAM_FLAVOR_TAG))
                ? data.getInt(ICECREAM_STREAK_TAG) + 1
                : 1; // different flavor: start a new streak

        if (streak >= ICECREAM_STREAK_NEEDED) {
            data.putInt(ICECREAM_STREAK_TAG, 0);
            data.remove(ICECREAM_FLAVOR_TAG);
            ProcessTransfur.setPlayerTransfurVariant(player, pair.getRandomVariant(player.getRandom()));
        } else {
            data.putInt(ICECREAM_STREAK_TAG, streak);
            data.putString(ICECREAM_FLAVOR_TAG, flavor);
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onRegisterRendererOverrides(RendererOverride.RegisterEvent event) {
            // Changed 0.16.0 bypasses PlayerRenderer.render (and therefore
            // RenderPlayerEvent.Pre) for transfurred players, so the feral cat
            // has to hook into Changed's renderer override pipeline instead.
            // Lower priority values win over Changed's TransfurredPlayerRenderer.
            event.registerOverride(AbstractClientPlayer.class, FeralCatRenderOverride::new,
                    FeralCatClientRenderer::isFeral, 500);

            // Hidden void cats win over every other player renderer, including
            // the feral cat renderer above and Changed's transfurred renderer.
            event.registerOverride(AbstractClientPlayer.class, ShadowHidePlayerRenderer::new,
                    player -> ClientShadowHideTracker.isHidden(player.getUUID()), 100);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            final String modVersion = getModVersion(MODID);
            final String changed = getModVersion("changed");
            final String addonPlus = getModVersion("changed_addon");

            ChangedExtras.LOGGER.info("=====================================================");
            ChangedExtras.LOGGER.info(" CHANGED EXTRAS v{} (CLIENT)", modVersion);
            ChangedExtras.LOGGER.info("=====================================================");

            // --- Requirements ---
            ChangedExtras.LOGGER.info(" REQUIREMENTS");
            ChangedExtras.LOGGER.info("  - Changed Minecraft Mod  0.16.0+   (found: {})", changed);
            ChangedExtras.LOGGER.info("  - Changed Addon Plus     2.9.9+    (found: {})", addonPlus);
            if (changed.equals("NOT FOUND") || addonPlus.equals("NOT FOUND")) {
                ChangedExtras.LOGGER.warn("  ! A required mod is missing. Changed Extras may");
                ChangedExtras.LOGGER.warn("    crash or not work correctly.");
            }

            // --- Environment (useful for bug reports) ---
            ChangedExtras.LOGGER.info(" ENVIRONMENT");
            ChangedExtras.LOGGER.info("  - Minecraft: {}", SharedConstants.getCurrentVersion().getName());
            ChangedExtras.LOGGER.info("  - Java:      {}", System.getProperty("java.version"));
            ChangedExtras.LOGGER.info("  - Mods:      {} loaded", ModList.get().size());

            // --- Support ---
            ChangedExtras.LOGGER.info(" SUPPORT");
            ChangedExtras.LOGGER.info("  - Discord: https://kattosaur.us/discord");
            ChangedExtras.LOGGER.info("  - Katto says hi! Come hang out and share feedback!");
            ChangedExtras.LOGGER.info("=====================================================");

            // --- Main-thread client registrations ---
            // The long sleeve shirt renderer (dyeable) is registered in onRegisterColorHandlers below.
            event.enqueueWork(() -> {
                AccessoryLayer.registerRenderer(
                        ChangedExtras.JAMMER_HEADPHONES.get(),
                        JammerHeadphonesRenderer::new
                );
                AccessoryLayer.registerRenderer(
                        ChangedExtras.KATTO_JACKET.get(),
                        KattoJacketRenderer::new
                );
                AccessoryLayer.registerRenderer(
                        ChangedExtras.BANDAGES.get(),
                        BandagesRenderer::new
                );
            });
            event.enqueueWork(() -> ItemProperties.register(
                    ChangedExtras.PALE_TEST.get(),
                    ResourceLocation.fromNamespaceAndPath(MODID, "positive"),
                    (stack, level, entity, seed) -> PaleTestItem.isPositive(stack) ? 1.0F : 0.0F
            ));
            event.enqueueWork(() -> ItemProperties.register(
                    ChangedExtras.PALE_TEST.get(),
                    ResourceLocation.fromNamespaceAndPath(MODID, "negative"),
                    (stack, level, entity, seed) -> PaleTestItem.isNegative(stack) ? 1.0F : 0.0F
            ));
            event.enqueueWork(() -> MenuScreens.register(
                    ChangedExtrasMenus.PILL_BOTTLE_MENU.get(),
                    PillBottleScreen::new
            ));
            event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                    ChangedExtras.BLUE_STONE_CRYSTAL.get(),
                    RenderType.translucent()
            ));

            MinecraftForge.EVENT_BUS.register(ClientEventHandler.class);
        }

        @SubscribeEvent
        public static void onRegisterColorHandlers(RegisterColorHandlersEvent.Item event) {
            AccessoryLayer.registerRenderer(
                    ChangedExtras.LONG_SLEEVE_SHIRT.get(),
                    DyeableClothingRenderer.of(clothingInnerModel(), EquipmentSlot.CHEST)
            );
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, PROTO_BEE_PRIMARY, PROTO_BEE_SECONDARY),
                    ChangedExtras.PROTO_BEE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, FOX_BEE_PRIMARY, FOX_BEE_SECONDARY),
                    ChangedExtras.FOX_BEE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, EXPERIMENT_PRIMARY, EXPERIMENT_SECONDARY),
                    ChangedExtras.EXPERIMENT_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, SCP_009_PRIMARY, SCP_009_SECONDARY),
                    ChangedExtras.SCP_009_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_HAZZY_PRIMARY, LATEX_HAZZY_SECONDARY),
                    ChangedExtras.LATEX_HAZZY_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_CATTE_PRIMARY, LATEX_CATTE_SECONDARY),
                    ChangedExtras.LATEX_CATTE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_HAKU_PRIMARY, LATEX_HAKU_SECONDARY),
                    ChangedExtras.LATEX_HAKU_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_THORNIII_PRIMARY, LATEX_THORNIII_SECONDARY),
                    ChangedExtras.LATEX_THORNIII_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_CARNELINE_PRIMARY, LATEX_CARNELINE_SECONDARY),
                    ChangedExtras.LATEX_CARNELINE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_PANTHER_PRIMARY, LATEX_PANTHER_SECONDARY),
                    ChangedExtras.LATEX_PANTHER_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, LATEX_KAIJU_PRIMARY, LATEX_KAIJU_SECONDARY),
                    ChangedExtras.LATEX_KAIJU_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, CONEKAT_PRIMARY, CONEKAT_MALE_SECONDARY),
                    ChangedExtras.CONEKAT_MALE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, CONEKAT_PRIMARY, CONEKAT_FEMALE_SECONDARY),
                    ChangedExtras.CONEKAT_FEMALE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, ARTIST_PRIMARY, ARTIST_SECONDARY),
                    ChangedExtras.ARTIST_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, MINT_CONEKAT_PRIMARY, MINT_CONEKAT_SECONDARY),
                    ChangedExtras.MINT_CONEKAT_MALE_SYRINGE.get(),
                    ChangedExtras.MINT_CONEKAT_FEMALE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, CHOCO_CONEKAT_PRIMARY, CHOCO_CONEKAT_SECONDARY),
                    ChangedExtras.CHOCO_CONEKAT_MALE_SYRINGE.get(),
                    ChangedExtras.CHOCO_CONEKAT_FEMALE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, STRAWBERRY_CONEKAT_PRIMARY, STRAWBERRY_CONEKAT_SECONDARY),
                    ChangedExtras.STRAWBERRY_CONEKAT_MALE_SYRINGE.get(),
                    ChangedExtras.STRAWBERRY_CONEKAT_FEMALE_SYRINGE.get());
            event.register((stack, tintIndex) -> syringeLayerColor(tintIndex, NEAPOLITAN_CONEKAT_PRIMARY, NEAPOLITAN_CONEKAT_SECONDARY),
                    ChangedExtras.NEAPOLITAN_CONEKAT_MALE_SYRINGE.get(),
                    ChangedExtras.NEAPOLITAN_CONEKAT_FEMALE_SYRINGE.get());
        }

        private static ArmorModel clothingInnerModel() {
            // Changed 0.16.0 and older exposed this as an ArmorModel enum constant.
            // Newer builds moved it into the ArmorModels registry, so resolve whichever exists at runtime.
            try {
                Class<?> armorModels = Class.forName(
                        "net.ltxprogrammer.changed.client.renderer.model.armor.ArmorModels",
                        true, ArmorModel.class.getClassLoader());
                return (ArmorModel) armorModels.getField("CLOTHING_INNER").get(null);
            } catch (ReflectiveOperationException ignored) {
                try {
                    return (ArmorModel) ArmorModel.class.getField("CLOTHING_INNER").get(null);
                } catch (ReflectiveOperationException exception) {
                    throw new IllegalStateException("Unable to locate Changed's CLOTHING_INNER armor model", exception);
                }
            }
        }

        private static int syringeLayerColor(int tintIndex, int primaryColor, int secondaryColor) {
            return switch (tintIndex) {
                case 0 -> primaryColor;
                case 1 -> secondaryColor;
                default -> 0xFFFFFF;
            };
        }

        @SubscribeEvent
        public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event) {
            JackpotSmokeParticleProvider.register(event);
        }
    }
}
