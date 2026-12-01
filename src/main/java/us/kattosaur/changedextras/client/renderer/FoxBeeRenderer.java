package us.kattosaur.changedextras.client.renderer;

import us.kattosaur.changedextras.ChangedExtras;
import us.kattosaur.changedextras.client.model.FoxBeeEntityModel;
import us.kattosaur.changedextras.entity.beasts.FoxBeeEntity;
import net.ltxprogrammer.changed.client.renderer.AdvancedHumanoidRenderer;
import net.ltxprogrammer.changed.client.renderer.layers.CustomEyesLayer;
import net.ltxprogrammer.changed.client.renderer.layers.GasMaskLayer;
import net.ltxprogrammer.changed.client.renderer.layers.TransfurCapeLayer;
import net.ltxprogrammer.changed.client.renderer.model.armor.ArmorLatexMaleWolfModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class FoxBeeRenderer extends AdvancedHumanoidRenderer<FoxBeeEntity, FoxBeeEntityModel> {
    private static final ResourceLocation BASE_TEXTURE =
            ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/entity/fox_bee/fox_bee.png");

    public FoxBeeRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new FoxBeeEntityModel(context.bakeLayer(FoxBeeEntityModel.LAYER_LOCATION)),
                ArmorLatexMaleWolfModel.MODEL_SET,
                0.5F
        );
        this.addLayer(TransfurCapeLayer.normalCape(this, context.getModelSet()));
        this.addLayer(new CustomEyesLayer<>(this, context.getModelSet()));
        this.addLayer(GasMaskLayer.forSnouted(this, context.getModelSet()));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull FoxBeeEntity entity) {
        return BASE_TEXTURE;
    }
}
