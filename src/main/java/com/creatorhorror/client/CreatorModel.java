package com.creatorhorror.client;

import com.creatorhorror.entity.CreatorEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;

public class CreatorModel extends EntityModel<CreatorEntity> {
    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart body;
    private final ModelPart[] limbs = new ModelPart[8];

    public CreatorModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = root.getChild("head");
        for (int i = 0; i < 8; i++) limbs[i] = root.getChild("limb" + i);
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        var root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create().uv(0, 0).cuboid(-5, -5, -4, 10, 13, 8), ModelTransform.pivot(0, 12, 0));
        root.addChild("head", ModelPartBuilder.create()
                .uv(0, 22).cuboid(-6, -6, -5, 12, 12, 10)
                .uv(0, 44).cuboid(-5, -4, -6, 10, 8, 2), ModelTransform.pivot(0, 6, -5));
        // Four long angular limbs on each side, arranged as spider-like arms/legs.
        float[][] pivots = {{-4,8,-2},{4,8,-2},{-4,12,0},{4,12,0},{-4,16,1},{4,16,1},{-3,19,1},{3,19,1}};
        for (int i = 0; i < 8; i++) {
            root.addChild("limb" + i, ModelPartBuilder.create().uv(24, 44)
                    .cuboid(-1.5f, 0, -1.5f, 3, 13, 3),
                    ModelTransform.pivot(pivots[i][0], pivots[i][1], pivots[i][2]));
        }
        return TexturedModelData.of(data, 64, 64);
    }

    @Override
    public void setAngles(CreatorEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        head.yaw = headYaw * 0.017453292F;
        head.pitch = headPitch * 0.017453292F;
        float run = entity.getStage() == 2 ? 1.0f : 0.12f;
        if (entity.isJumpscaring()) run = 1.8f;
        for (int i = 0; i < limbs.length; i++) {
            float side = (i % 2 == 0) ? 1 : -1;
            float phase = animationProgress * (entity.getStage() == 2 ? 1.15f : 0.18f) + i * 0.75f;
            limbs[i].pitch = (float)Math.cos(phase) * 0.65f * run + (i < 4 ? -0.35f : 0.35f);
            limbs[i].roll = side * (0.45f + (float)Math.sin(phase) * 0.22f);
        }
        body.pitch = entity.isJumpscaring() ? -0.55f : 0.05f;
        head.pitch += entity.isJumpscaring() ? -0.35f : 0;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        root.render(matrices, vertices, light, overlay, color);
    }
}
