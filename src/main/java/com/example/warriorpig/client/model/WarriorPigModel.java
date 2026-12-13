package com.example.warriorpig.client.model;

import com.example.warriorpig.WarriorPigMod;
import com.example.warriorpig.entity.WarriorPigEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;

public class WarriorPigModel extends EntityModel<WarriorPigEntity> implements ArmedModel {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(WarriorPigMod.MOD_ID, "warrior_pig"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public WarriorPigModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.rightArm = this.body.getChild("right_arm");
        this.leftArm = this.body.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition part = mesh.getRoot();

        PartDefinition body = part.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(28, 8).addBox(-5.0F, -14.0F, -4.0F, 10.0F, 14.0F, 8.0F),
                PartPose.offset(0.0F, 18.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(16, 16).addBox(-2.0F, -4.0F, -5.0F, 4.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(-6.0F, -12.0F, 0.0F));

        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 10.0F, 4.0F),
                PartPose.offset(6.0F, -12.0F, 0.0F));

        part.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(-3.0F, 18.0F, 0.0F));

        part.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F),
                PartPose.offset(3.0F, 18.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    private static float easeOutCubic(float t) {
        return 1.0F - (float) Math.pow(1.0F - t, 3);
    }

    private static float smoothStep(float edge0, float edge1, float x) {
        float t = Mth.clamp((x - edge0) / (edge1 - edge0), 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    @Override
    public void setupAnim(WarriorPigEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float partialTick = ageInTicks - entity.tickCount;
        float progress = entity.getDrawProgress(partialTick);

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180F);
        this.head.xRot = headPitch * ((float) Math.PI / 180F);

        if (progress < 1.0F) {
            float standEase = easeOutCubic(Mth.clamp(progress / 0.55F, 0.0F, 1.0F));

            this.body.xRot = Mth.lerp(standEase, (float) Math.PI / 2.0F, 0.08F);
            this.body.y = Mth.lerp(standEase, 20.0F, 18.0F);
            this.head.xRot -= this.body.xRot;

            float twistIn = smoothStep(0.1F, 0.5F, progress);
            float twistOut = smoothStep(0.5F, 0.95F, progress);
            this.body.yRot = (twistIn * 0.45F) - (twistOut * 0.65F);

            float reachBack = smoothStep(0.0F, 0.5F, progress);
            float slashForward = smoothStep(0.5F, 1.0F, progress);

            float reachPitch = Mth.lerp(reachBack, -(float) Math.PI / 2.0F, -2.95F);
            this.rightArm.xRot = Mth.lerp(slashForward, reachPitch, -0.85F);

            float arcFlare = Mth.sin(slashForward * (float) Math.PI) * 0.85F;
            this.rightArm.zRot = arcFlare + (slashForward * 0.15F);
            this.rightArm.yRot = Mth.lerp(slashForward, -0.35F, -0.25F);

            this.leftArm.xRot = Mth.lerp(standEase, -(float) Math.PI / 2.0F, 0.35F);
            this.leftArm.zRot = -Mth.sin(progress * (float) Math.PI) * 0.55F - 0.15F;

            this.rightLeg.xRot = -0.15F * standEase;
            this.leftLeg.xRot = 0.20F * standEase;
        } else {
            float walkSpeed = 0.85F;
            this.rightLeg.xRot = Mth.cos(limbSwing * walkSpeed) * 1.1F * limbSwingAmount;
            this.leftLeg.xRot = Mth.cos(limbSwing * walkSpeed + (float) Math.PI) * 1.1F * limbSwingAmount;

            this.body.xRot = 0.12F + Mth.cos(ageInTicks * 0.12F) * 0.03F;
            this.body.yRot = -0.20F;

            float swing = this.attackTime;
            if (swing > 0.0F) {
                float slashCurve = Mth.sin(Mth.sqrt(swing) * ((float) Math.PI * 2.0F));
                this.body.yRot = slashCurve * 0.45F;
                this.rightArm.xRot = -0.85F - Mth.sin(swing * (float) Math.PI) * 1.65F;
                this.rightArm.yRot = -0.25F + slashCurve * 0.6F;
                this.rightArm.zRot = 0.15F + Mth.sin(swing * (float) Math.PI) * 0.45F;
            } else {
                this.rightArm.xRot = -0.85F + Mth.cos(ageInTicks * 0.12F) * 0.06F
                        + Mth.cos(limbSwing * walkSpeed) * 0.25F * limbSwingAmount;
                this.rightArm.yRot = -0.25F;
                this.rightArm.zRot = 0.15F;
            }

            this.leftArm.xRot = 0.35F + Mth.cos(limbSwing * walkSpeed) * 0.7F * limbSwingAmount;
            this.leftArm.zRot = -0.15F - Mth.cos(ageInTicks * 0.12F) * 0.04F;
        }
    }

    @Override
    public void translateToHand(HumanoidArm arm, PoseStack poseStack) {
        this.body.translateAndRotate(poseStack);
        ModelPart armPart = (arm == HumanoidArm.RIGHT) ? this.rightArm : this.leftArm;
        armPart.translateAndRotate(poseStack);
        poseStack.translate(0.0F, 0.45F, -0.05F);
        poseStack.mulPose(Axis.XP.rotationDegrees(15.0F));
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                               int packedOverlay, float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
