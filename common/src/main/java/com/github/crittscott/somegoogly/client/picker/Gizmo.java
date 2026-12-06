package com.github.crittscott.somegoogly.client.picker;

import com.github.crittscott.somegoogly.eye.state.EyeColor;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

import org.joml.Matrix4f;

import java.util.Optional;

/**
 * Draws the Blockbench/Blender-style transform gizmo for the selected part: RGB = XYZ axes (3
 * blocks each way), a cube only on each positive end, and an origin marker. Rendered in the part's
 * local frame with depth-testing off so the origin — buried inside the mob mesh — stays visible.
 */
public final class Gizmo {

    private static final float AXIS_LEN = 3.0f;
    private static final float END_CUBE = 0.10f;
    private static final RenderPipeline GIZMO_PIPELINE =
            RenderPipelines.register(
                    RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
                            .withLocation(
                                    Identifier.fromNamespaceAndPath(
                                            "somegoogly", "pipeline/gizmo_lines"))
                            .withDepthStencilState(
                                    new DepthStencilState(CompareOp.ALWAYS_PASS, false, 0F, 0F))
                            .withColorTargetState(
                                    new ColorTargetState(
                                            Optional.of(BlendFunction.TRANSLUCENT),
                                            ColorTargetState.WRITE_RED
                                                    | ColorTargetState.WRITE_GREEN
                                                    | ColorTargetState.WRITE_BLUE
                                                    | ColorTargetState.WRITE_ALPHA))
                            .withCull(false)
                            .build());
    // The render type depends on the pipeline initialized above.
    private static final RenderType GIZMO_LINES =
            RenderType.create(
                    "somegoogly_gizmo_lines",
                    RenderSetup.builder(GIZMO_PIPELINE).bufferSize(256).createRenderSetup());
    private static final float LINE_WIDTH = 1.0f;
    private static final float NEGATIVE_AXIS_BRIGHTNESS = 0.4f;
    private static final float ORIGIN_CUBE = 0.06f;

    private static final EyeColor X_COLOR = new EyeColor(1.0f, 0.15f, 0.15f);
    private static final EyeColor Y_COLOR = new EyeColor(0.15f, 1.0f, 0.15f);
    private static final EyeColor Z_COLOR = new EyeColor(0.25f, 0.45f, 1.0f);

    private Gizmo() {}

    private static void axis(
            PoseStack.Pose pose, VertexConsumer vc, float x, float y, float z, EyeColor color) {
        float r = color.r(), g = color.g(), b = color.b();
        line(pose, vc, 0, 0, 0, x, y, z, r, g, b); // positive (bright)
        line(
                pose,
                vc,
                0,
                0,
                0,
                -x,
                -y,
                -z,
                r * NEGATIVE_AXIS_BRIGHTNESS,
                g * NEGATIVE_AXIS_BRIGHTNESS,
                b * NEGATIVE_AXIS_BRIGHTNESS); // negative (dim)
    }

    private static void cube(
            PoseStack.Pose pose,
            VertexConsumer vc,
            float cx,
            float cy,
            float cz,
            float h,
            EyeColor color) {
        float r = color.r(), g = color.g(), b = color.b();
        for (int first = -1; first <= 1; first += 2) {
            for (int second = -1; second <= 1; second += 2) {
                float a = first * h, c = second * h;
                line(pose, vc, cx - h, cy + a, cz + c, cx + h, cy + a, cz + c, r, g, b);
                line(pose, vc, cx + a, cy - h, cz + c, cx + a, cy + h, cz + c, r, g, b);
                line(pose, vc, cx + a, cy + c, cz - h, cx + a, cy + c, cz + h, r, g, b);
            }
        }
    }

    /**
     * Submit the axis gizmo at the current pose origin.
     *
     * @param poseStack the pose whose origin and axes the gizmo shows
     * @param collector the buffers to draw the gizmo lines into
     */
    public static void draw(PoseStack poseStack, SubmitNodeCollector collector) {
        collector.submitCustomGeometry(poseStack, GIZMO_LINES, Gizmo::emit);
    }

    private static void emit(PoseStack.Pose pose, VertexConsumer vc) {
        // Axes: bright toward +, dim toward - (the + end also gets a cube as the only label).
        axis(pose, vc, AXIS_LEN, 0, 0, X_COLOR); // X red
        axis(pose, vc, 0, AXIS_LEN, 0, Y_COLOR); // Y green
        axis(pose, vc, 0, 0, AXIS_LEN, Z_COLOR); // Z blue

        // Positive-end cubes.
        cube(pose, vc, AXIS_LEN, 0, 0, END_CUBE, X_COLOR);
        cube(pose, vc, 0, AXIS_LEN, 0, END_CUBE, Y_COLOR);
        cube(pose, vc, 0, 0, AXIS_LEN, END_CUBE, Z_COLOR);

        // Origin marker.
        cube(pose, vc, 0, 0, 0, ORIGIN_CUBE, EyeColor.WHITE);
    }

    private static void line(
            PoseStack.Pose pose,
            VertexConsumer vc,
            float x1,
            float y1,
            float z1,
            float x2,
            float y2,
            float z2,
            float r,
            float g,
            float b) {
        Matrix4f m = pose.pose();
        float nx = x2 - x1, ny = y2 - y1, nz = z2 - z1;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0e-5f) {
            nx /= len;
            ny /= len;
            nz /= len;
        }
        vc.addVertex(m, x1, y1, z1)
                .setColor(r, g, b, 1.0f)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(LINE_WIDTH);
        vc.addVertex(m, x2, y2, z2)
                .setColor(r, g, b, 1.0f)
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(LINE_WIDTH);
    }
}
