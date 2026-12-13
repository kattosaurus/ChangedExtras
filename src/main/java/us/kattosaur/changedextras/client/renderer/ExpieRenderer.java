package us.kattosaur.changedextras.client.renderer;

import us.kattosaur.changedextras.ChangedExtras;
import us.kattosaur.changedextras.client.model.ExpieEntityModel;
import us.kattosaur.changedextras.entity.beasts.ExpieEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWolfModel;
import net.ltxprogrammer.changed.util.Color3;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ExpieRenderer extends AdvancedHumanoidRenderer<ExpieEntity, ExpieEntityModel> {
    private static final ResourceLocation BASE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/experiment/expie.png");

    public ExpieRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new ExpieEntityModel(context.bakeLayer(ExpieEntityModel.LAYER_LOCATION)),
                ArmorLatexMaleWolfModel.MODEL_SET,
                0.5F
        );
        this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
        this.addLayer(CustomEyesLayer.<ExpieEntityModel, ExpieEntity>builder(this, context.getModelSet())
                .withSclera(CustomEyesLayer.fixedColor(Color3.fromInt(0xF0BB8F)))
                .withLeftIris(CustomEyesLayer.fixedColor(Color3.fromInt(0x000000)))
                .withRightIris(CustomEyesLayer.fixedColor(Color3.fromInt(0x000000)))
                .build());
        this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull ExpieEntity entity) {
        return BASE_TEXTURE;
    }
}
