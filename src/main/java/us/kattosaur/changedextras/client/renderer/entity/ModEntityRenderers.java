package us.kattosaur.changedextras.client.renderer.entity;
import us.kattosaur.changedextras.entity.ModEntities;

import us.kattosaur.changedextras.ChangedExtras;
import us.kattosaur.changedextras.client.renderer.ProtoBeeRenderer;
import us.kattosaur.changedextras.client.renderer.FoxBeeRenderer;
import us.kattosaur.changedextras.client.renderer.ExpieRenderer;
import us.kattosaur.changedextras.client.renderer.entity.LatexCatteRenderer;
import us.kattosaur.changedextras.client.model.*;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexFemaleCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleCatModel;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleSquidDogModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.resources.ResourceLocation;
import static net.ltxprogrammer.changed.init.ChangedEntityRenderers.registerHumanoid;

@Mod.EventBusSubscriber(modid = ChangedExtras.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ModEntityRenderers {
    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        registerHumanoid(event, ModEntities.CONEKAT_MALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatMaleEntityModel(context.bakeLayer(ConeKatMaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexMaleCatModel.MODEL_SET));
        registerHumanoid(event, ModEntities.CONEKAT_FEMALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatFemaleEntityModel(context.bakeLayer(ConeKatFemaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexFemaleCatModel.MODEL_SET));
        registerHumanoid(event, ModEntities.MINT_CONEKAT_MALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatMaleEntityModel(context.bakeLayer(ConeKatMaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexMaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/mint_conekat.png")));
        registerHumanoid(event, ModEntities.MINT_CONEKAT_FEMALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatFemaleEntityModel(context.bakeLayer(ConeKatFemaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexFemaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/mint_conekat.png")));
        registerHumanoid(event, ModEntities.CHOCO_CONEKAT_MALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatMaleEntityModel(context.bakeLayer(ConeKatMaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexMaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/choco_conekat.png")));
        registerHumanoid(event, ModEntities.CHOCO_CONEKAT_FEMALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatFemaleEntityModel(context.bakeLayer(ConeKatFemaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexFemaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/choco_conekat.png")));
        registerHumanoid(event, ModEntities.STRAWBERRY_CONEKAT_MALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatMaleEntityModel(context.bakeLayer(ConeKatMaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexMaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/strawberry_conekat.png")));
        registerHumanoid(event, ModEntities.STRAWBERRY_CONEKAT_FEMALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatFemaleEntityModel(context.bakeLayer(ConeKatFemaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexFemaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/strawberry_conekat.png")));
        registerHumanoid(event, ModEntities.NEAPOLITAN_CONEKAT_MALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatMaleEntityModel(context.bakeLayer(ConeKatMaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexMaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/neapolitan_conekat.png")));
        registerHumanoid(event, ModEntities.NEAPOLITAN_CONEKAT_FEMALE.get(),
                context -> new ConeKatRenderer<>(context,
                        new ConeKatFemaleEntityModel(context.bakeLayer(ConeKatFemaleEntityModel.LAYER_LOCATION)),
                        ArmorLatexFemaleCatModel.MODEL_SET,
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/conekat/neapolitan_conekat.png")));
        registerHumanoid(event, ModEntities.WHITE_CAT.get(),
                context -> new WhiteCatRenderer<>(context, new WhiteCatEntityModel<>(context.bakeLayer(WhiteCatEntityModel.LAYER_LOCATION))));
        registerHumanoid(event, ModEntities.VOID_CAT.get(), VoidCatRenderer::new);
        registerHumanoid(event, ModEntities.ARTIST.get(),
                ArtistRenderer::new);
        registerHumanoid(event, ModEntities.KATT.get(),
                KattRenderer::new);
        registerHumanoid(event, ModEntities.JAMMER.get(),
                JammerRenderer::new);
        registerHumanoid(event, ModEntities.PROTO_BEE.get(),
                ProtoBeeRenderer::new);
        registerHumanoid(event, ModEntities.FOX_BEE.get(),
                FoxBeeRenderer::new);
        registerHumanoid(event, ModEntities.EXPERIMENT.get(),
                ExpieRenderer::new);
        registerHumanoid(event, ModEntities.LATEX_CATTE.get(),
                context -> new LatexCatteRenderer<>(context, new LatexCatteEntityModel<>(context.bakeLayer(LatexCatteEntityModel.LAYER_LOCATION))));
        registerHumanoid(event, ModEntities.LATEX_HAKU.get(),
                LatexHakuRenderer::new);
        registerHumanoid(event, ModEntities.SCP_009.get(),
                context -> new ModEntityRenderer<>(context,
                        new Scp009EntityModel(context.bakeLayer(Scp009EntityModel.LAYER_LOCATION)),
                        ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/scp_009/scp_009.png")));
        registerHumanoid(event, ModEntities.LATEX_HAZZY.get(),
                LatexHazzyRenderer::new);
        registerHumanoid(event, ModEntities.LATEX_THORNIII.get(), LatexThorniiiRenderer::new);
        registerHumanoid(event, ModEntities.LATEX_CARNELINE.get(),
                context -> new LatexCarnelineRenderer(context, new LatexCarnelineEntityModel<>(context.bakeLayer(LatexCarnelineEntityModel.LAYER_LOCATION))));
        registerHumanoid(event, ModEntities.LATEX_PANTHER.get(),
                context -> new LatexPantherRenderer(context, new LatexPantherEntityModel<>(context.bakeLayer(LatexPantherEntityModel.LAYER_LOCATION))));
        registerHumanoid(event, ModEntities.LATEX_KAIJU.get(),
                context -> new LatexKaijuRenderer(context, new LatexKaijuEntityModel<>(context.bakeLayer(LatexKaijuEntityModel.LAYER_LOCATION))));
        event.registerEntityRenderer(ModEntities.SNEP.get(), SnepRenderer::new);
    }
}
