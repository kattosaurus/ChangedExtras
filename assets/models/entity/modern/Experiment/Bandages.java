// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


public class KetModel<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation("modid", "ketmodel"), "main");
	private final ModelPart BandageLeftArm;
	private final ModelPart BandageTorso;
	private final ModelPart BandageHead;

	public KetModel(ModelPart root) {
		this.BandageLeftArm = root.getChild("BandageLeftArm");
		this.BandageTorso = root.getChild("BandageTorso");
		this.BandageHead = root.getChild("BandageHead");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition BandageLeftArm = partdefinition.addOrReplaceChild("BandageLeftArm", CubeListBuilder.create().texOffs(0, 20).addBox(-3.0F, -4.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(7.0F, 8.0F, 0.0F));

		PartDefinition BandageTorso = partdefinition.addOrReplaceChild("BandageTorso", CubeListBuilder.create().texOffs(0, 11).addBox(-5.0F, -4.0F, -2.0F, 8.0F, 5.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(1.0F, 6.0F, 0.0F));

		PartDefinition BandageHead = partdefinition.addOrReplaceChild("BandageHead", CubeListBuilder.create(), PartPose.offset(1.0F, -5.0F, 0.0F));

		PartDefinition bandage3_r1 = BandageHead.addOrReplaceChild("bandage3_r1", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -2.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.1309F));

		return LayerDefinition.create(meshdefinition, 32, 32);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		BandageLeftArm.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		BandageTorso.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
		BandageHead.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}