package me.visuals;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

/** Draws hats and wings on your own player. Model space: +y is down, +z is behind you. */
public class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final float PX = 1f / 16f;

    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light,
                       AvatarRenderState state, float yRot, float xRot) {
        var me = Minecraft.getInstance().player;
        if (me == null || state.id != me.getId() || state.isInvisible) return;

        int color = Config.COLORS[Config.color];

        if (Config.hat != 0) {
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            collector.submitCustomGeometry(pose, RenderTypes.debugQuads(),
                    (p, v) -> hat(p, v, color, state.ageInTicks));
            pose.popPose();
        }

        if (Config.wings != 0) {
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            collector.submitCustomGeometry(pose, RenderTypes.debugQuads(),
                    (p, v) -> wings(p, v, color, state.ageInTicks));
            pose.popPose();
        }
    }

    private static void hat(PoseStack.Pose p, VertexConsumer v, int color, float age) {
        float top = -8.6f; // just above the head and the hat skin layer
        switch (Config.hat) {
            case 1 -> { // crown
                int gold = 0xFFC827;
                ring(p, v, 4.6f, 4.6f, top + 1.2f, top - 0.6f, gold, 8);
                for (int i = 0; i < 8; i++) {
                    double a = Math.PI * 2 * i / 8, b = Math.PI * 2 * (i + 1) / 8, m = (a + b) / 2;
                    float ax = cos(a) * 4.6f, az = sin(a) * 4.6f;
                    float bx = cos(b) * 4.6f, bz = sin(b) * 4.6f;
                    float mx = cos(m) * 4.6f, mz = sin(m) * 4.6f;
                    quad(p, v, gold, 255,
                            ax, top - 0.6f, az, bx, top - 0.6f, bz,
                            mx, top - 3.4f, mz, mx, top - 3.4f, mz);
                    box(p, v, mx - 0.5f, top - 4.0f, mz - 0.5f, mx + 0.5f, top - 3.0f, mz + 0.5f, color);
                }
            }
            case 2 -> { // top hat
                box(p, v, -6f, top - 0.5f, -6f, 6f, top + 0.5f, 6f, 0x151515);
                box(p, v, -3.8f, top - 7f, -3.8f, 3.8f, top - 0.5f, 3.8f, 0x1D1D1D);
                box(p, v, -3.95f, top - 2f, -3.95f, 3.95f, top - 0.6f, 3.95f, color);
            }
            case 3 -> { // santa hat
                box(p, v, -4.8f, top - 0.6f, -4.8f, 4.8f, top + 1.2f, 4.8f, 0xFFFFFF);
                ring(p, v, 4.3f, 2.8f, top - 0.6f, top - 3.5f, 0xD81E2C, 12);
                ring(p, v, 2.8f, 0.4f, top - 3.5f, top - 7f, 0xD81E2C, 12);
                box(p, v, -1.2f, top - 8.4f, -1.2f, 1.2f, top - 6f, 1.2f, 0xFFFFFF);
            }
            case 4 -> { // halo
                float y = top - 3f + (float) Math.sin(age * 0.1f) * 0.5f;
                for (int i = 0; i < 24; i++) {
                    double a = Math.PI * 2 * i / 24, b = Math.PI * 2 * (i + 1) / 24;
                    quad(p, v, color, 255,
                            cos(a) * 3.2f, y, sin(a) * 3.2f, cos(b) * 3.2f, y, sin(b) * 3.2f,
                            cos(b) * 4.6f, y, sin(b) * 4.6f, cos(a) * 4.6f, y, sin(a) * 4.6f);
                }
            }
            default -> {
            }
        }
    }

    // Outline points of one wing: {outwards, down}, in pixels from the shoulder.
    private static final float[][] ANGEL = {
            {0, 0}, {5, -5}, {11, -8}, {18, -7}, {16, -2}, {17, 2}, {13, 2},
            {13, 7}, {9, 6}, {8, 11}, {4, 8}, {0, 5}
    };
    private static final float[][] DEMON = {
            {0, 0}, {6, -7}, {12, -10}, {20, -8}, {17, -3}, {19, 5}, {13, 2},
            {12, 10}, {8, 4}, {4, 9}, {0, 4}
    };

    private static void wings(PoseStack.Pose p, VertexConsumer v, int color, float age) {
        float[][] shape = Config.wings == 1 ? ANGEL : DEMON;
        float flap = 0.45f + (float) Math.sin(age * 0.12f) * 0.25f;
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i < shape.length - 1; i++) {
                float[] a = shape[0], b = shape[i], c = shape[i + 1];
                int shade = i % 2 == 0 ? color : darker(color);
                vertex(p, v, side, a, flap, shade);
                vertex(p, v, side, b, flap, shade);
                vertex(p, v, side, c, flap, shade);
                vertex(p, v, side, c, flap, shade);
            }
        }
    }

    private static void vertex(PoseStack.Pose p, VertexConsumer v, int side, float[] point,
                               float flap, int color) {
        float x = side * (1f + point[0] * (float) Math.cos(flap));
        float y = 3f + point[1];
        float z = 2.6f + point[0] * (float) Math.sin(flap);
        v.addVertex(p, x * PX, y * PX, z * PX).setColor(0xE6000000 | color);
    }

    private static int darker(int c) {
        return ((c >> 1) & 0x7F7F7F) + ((c >> 2) & 0x3F3F3F);
    }

    private static float cos(double a) {
        return (float) Math.cos(a);
    }

    private static float sin(double a) {
        return (float) Math.sin(a);
    }

    /** A tube that can narrow from the bottom radius to the top radius. */
    private static void ring(PoseStack.Pose p, VertexConsumer v, float r1, float r2,
                             float y1, float y2, int color, int sides) {
        for (int i = 0; i < sides; i++) {
            double a = Math.PI * 2 * i / sides, b = Math.PI * 2 * (i + 1) / sides;
            int shade = i % 2 == 0 ? color : darker(color) + ((color >> 2) & 0x3F3F3F);
            quad(p, v, shade, 255,
                    cos(a) * r1, y1, sin(a) * r1, cos(b) * r1, y1, sin(b) * r1,
                    cos(b) * r2, y2, sin(b) * r2, cos(a) * r2, y2, sin(a) * r2);
        }
    }

    private static void box(PoseStack.Pose p, VertexConsumer v, float x1, float y1, float z1,
                            float x2, float y2, float z2, int c) {
        int side = darker(c) + ((c >> 2) & 0x3F3F3F);
        quad(p, v, c, 255, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(p, v, darker(c), 255, x1, y2, z1, x2, y2, z1, x2, y2, z2, x1, y2, z2);
        quad(p, v, side, 255, x1, y1, z1, x2, y1, z1, x2, y2, z1, x1, y2, z1);
        quad(p, v, side, 255, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(p, v, darker(c), 255, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(p, v, darker(c), 255, x2, y1, z1, x2, y1, z2, x2, y2, z2, x2, y2, z1);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer v, int rgb, int alpha, float... q) {
        for (int i = 0; i < 12; i += 3) {
            v.addVertex(p, q[i] * PX, q[i + 1] * PX, q[i + 2] * PX).setColor((alpha << 24) | rgb);
        }
    }
}
