package net.satisfy.nethervinery.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.nethervinery.core.block.entity.NetherLatticeBlockEntity;
import net.satisfy.nethervinery.core.registry.NetherObjectRegistry;
import net.satisfy.nethervinery.core.util.NetherVineryIdentifier;
import net.satisfy.vinery.core.block.LatticeBlock;
import net.satisfy.vinery.core.registry.GrapeTypeRegistry;
import net.satisfy.vinery.core.util.GeneralUtil;
import net.satisfy.vinery.core.util.GrapeType;

import java.util.HashMap;
import java.util.Map;

public class NetherLatticeRenderer implements BlockEntityRenderer<NetherLatticeBlockEntity> {
    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(NetherVineryIdentifier.of("lattice"), "main");
    private static final ResourceLocation DEFAULT_TEXTURE = NetherVineryIdentifier.of("textures/block/reinforced_crimson_planks.png");
    private static Map<Block, ResourceLocation> textureMap;

    private final ModelPart growingRed;
    private final ModelPart sprout;
    private final ModelPart growingWhite;
    private final ModelPart mesh;
    private final ModelPart supportRight;
    private final ModelPart cornerBracesRight;
    private final ModelPart supportLeft;
    private final ModelPart cornerBracesLeft;
    private final ModelPart growingRedFloor;
    private final ModelPart sproutFloor;
    private final ModelPart growingWhiteFloor;
    private final ModelPart latticeParts;
    private final ModelPart hanging1;
    private final ModelPart hanging2;

    public NetherLatticeRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart root = context.bakeLayer(LAYER_LOCATION);

        ModelPart latticeWall = root.getChild("lattice_wall");
        ModelPart grapeCluster = latticeWall.getChild("grape_cluster");
        this.growingRed = grapeCluster.getChild("growing_red");
        this.sprout = grapeCluster.getChild("sprout");
        this.growingWhite = grapeCluster.getChild("growing_white");
        this.mesh = latticeWall.getChild("mesh");
        this.supportRight = latticeWall.getChild("support_right");
        this.cornerBracesRight = latticeWall.getChild("corner_braces_right");
        this.supportLeft = latticeWall.getChild("support_left");
        this.cornerBracesLeft = latticeWall.getChild("corner_braces_left");

        ModelPart latticeFloor = root.getChild("lattice_floor");
        ModelPart grapeClusterFloor = latticeFloor.getChild("grape_cluster_floor");
        this.growingRedFloor = grapeClusterFloor.getChild("growing_red_floor");
        this.sproutFloor = grapeClusterFloor.getChild("sprout_floor");
        this.growingWhiteFloor = grapeClusterFloor.getChild("growing_white_floor");
        this.latticeParts = latticeFloor.getChild("lattice_parts");
        this.hanging1 = grapeClusterFloor.getChild("hanging_1_r1");
        this.hanging2 = grapeClusterFloor.getChild("hanging_2_r1");
    }

    public static LayerDefinition getTexturedModelData() {
        return net.satisfy.vinery.client.render.block.LatticeRenderer.getTexturedModelData();
    }

    @Override
    public void render(NetherLatticeBlockEntity blockEntity, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        poseStack.pushPose();

        BlockState state = blockEntity.getBlockState();
        Direction direction = state.getValue(LatticeBlock.FACING);
        boolean support = state.getValue(LatticeBlock.SUPPORT);
        boolean bottom = state.getValue(LatticeBlock.BOTTOM);
        GeneralUtil.LineConnectingType type = state.getValue(LatticeBlock.TYPE);
        int age = state.getValue(LatticeBlock.AGE);
        GrapeType grapeType = state.getValue(LatticeBlock.GRAPE);

        poseStack.translate(0.5, 0, 0.5);
        poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
        poseStack.scale(1.0f, -1.0f, -1.0f);

        ResourceLocation texture = getTextureMap().getOrDefault(state.getBlock(), DEFAULT_TEXTURE);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));

        if (bottom) {
            poseStack.mulPose(Axis.ZP.rotationDegrees(180f));
            poseStack.scale(1.0f, -1.0f, -1.0f);
            latticeParts.render(poseStack, consumer, packedLight, packedOverlay);
        } else {
            mesh.render(poseStack, consumer, packedLight, packedOverlay);

            if (type != GeneralUtil.LineConnectingType.MIDDLE && type != GeneralUtil.LineConnectingType.LEFT) {
                supportRight.render(poseStack, consumer, packedLight, packedOverlay);
                if (support) {
                    cornerBracesRight.render(poseStack, consumer, packedLight, packedOverlay);
                }
            }

            if (type != GeneralUtil.LineConnectingType.MIDDLE && type != GeneralUtil.LineConnectingType.RIGHT) {
                supportLeft.render(poseStack, consumer, packedLight, packedOverlay);
                if (support) {
                    cornerBracesLeft.render(poseStack, consumer, packedLight, packedOverlay);
                }
            }
        }

        if (!grapeType.equals(GrapeTypeRegistry.NONE)) {
            boolean isRed = grapeType.isRed();
            if (bottom) {
                if (age < 4) {
                    sproutFloor.render(poseStack, consumer, packedLight, packedOverlay);
                } else if (isRed) {
                    growingRedFloor.render(poseStack, consumer, packedLight, packedOverlay);
                } else {
                    growingWhiteFloor.render(poseStack, consumer, packedLight, packedOverlay);
                }
            } else if (age < 4) {
                sprout.render(poseStack, consumer, packedLight, packedOverlay);
            } else if (isRed) {
                growingRed.render(poseStack, consumer, packedLight, packedOverlay);
            } else {
                growingWhite.render(poseStack, consumer, packedLight, packedOverlay);
            }
        }

        if (bottom && blockEntity.shouldShowHanging()) {
            poseStack.pushPose();
            poseStack.translate(0.0, 0.0, 0.0);
            poseStack.mulPose(Axis.YP.rotationDegrees(-direction.toYRot()));
            poseStack.scale(1.0f, -1.0f, -1.0f);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180f));

            RandomSource random = RandomSource.create(blockEntity.getBlockPos().asLong());
            float offsetX = Mth.lerp(random.nextFloat(), -0.02f, 0.0f);
            float offsetZ = Mth.lerp(random.nextFloat(), -0.02f, 0.0f);
            poseStack.translate(offsetX, -0.2f, offsetZ);

            hanging1.render(poseStack, consumer, packedLight, packedOverlay);
            hanging2.render(poseStack, consumer, packedLight, packedOverlay);
            poseStack.popPose();
        }

        poseStack.popPose();
    }

    private static Map<Block, ResourceLocation> getTextureMap() {
        if (textureMap == null) {
            textureMap = new HashMap<>();
            textureMap.put(NetherObjectRegistry.WARPED_LATTICE.get(), NetherVineryIdentifier.of("textures/block/reinforced_warped_planks.png"));
            textureMap.put(NetherObjectRegistry.CRIMSON_LATTICE.get(), NetherVineryIdentifier.of("textures/block/reinforced_crimson_planks.png"));
        }
        return textureMap;
    }
}