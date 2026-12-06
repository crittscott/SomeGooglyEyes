package com.github.crittscott.somegoogly.client.render;

import com.github.crittscott.somegoogly.client.ClientEyeRuntime;
import com.github.crittscott.somegoogly.client.GooglyTracker;
import com.github.crittscott.somegoogly.client.PresentationEyes;
import com.github.crittscott.somegoogly.client.compat.ClientIntegrationFailures;
import com.github.crittscott.somegoogly.client.picker.ModelPartVocabulary;
import com.github.crittscott.somegoogly.client.render.resolver.Attachment;
import com.github.crittscott.somegoogly.client.render.resolver.Resolvers;
import com.github.crittscott.somegoogly.config.ClientEyeConfigs;
import com.github.crittscott.somegoogly.eye.HeadInfo;
import com.github.crittscott.somegoogly.eye.state.AppearanceOverride;
import com.github.crittscott.somegoogly.eye.state.SkullEyeState;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PiglinHeadModel;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

import org.jetbrains.annotations.Contract;
import org.joml.Quaternionf;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

/**
 * Draws the eyes of placed mob heads and head items. Mixins bracket a placed head's draw with
 * {@link ClientEyeRuntime#beginHead} and a head item's with {@link ClientEyeRuntime#beginHeadItem},
 * both ending in {@link ClientEyeRuntime#endItemDraw}, and call {@link #render} right after the
 * head model is drawn, in the model's space. A placed head's eyes are live ({@link
 * PresentationEyes}); GUI and framed head items use configured pupils and ambient expressions;
 * other items rest. Worn heads share the model draw without either bracket, so they draw no eyes.
 *
 * <p>The eyes attach to the model's head part. A vanilla head model shares that part with its mob,
 * so the mob's definition places them as they are. The Heads mod's models rebuild their mob's part
 * elsewhere, sometimes at another size or tilt, so each of its heads carries the eyes through a
 * {@link Placement} fitted from the two models' cubes. Honors the client display settings by the
 * head's mob and the server's {@code googlyEyesEnabled} switch.
 */
public final class SkullEyeRenderer {

    /** The usual field name for a modded head model's face part. */
    private static final String HEAD_FIELD = "head";

    /** Each modded head model class's field holding its head part, or empty when it has none. */
    private static final Map<Class<?>, Optional<Field>> HEAD_FIELDS = new HashMap<>();

    private static final float PIXELS_PER_BLOCK = 16F;

    /** Fitted placements by head model and eye attach token; empty where fitting failed. */
    private static final IdentityHashMap<Model, Map<String, Optional<Placement>>> PLACEMENTS =
            new IdentityHashMap<>();

    /** Twilight Forest trophy identities and the model part each exposes as its face. */
    private static final Map<String, String> TROPHY_HEAD_FIELDS =
            Map.of(
                    "twilightforest.client.model.tileentity.AlphaYetiTrophyModel", "main",
                    "twilightforest.client.model.tileentity.KnightPhantomTrophyModel", "helmet",
                    "twilightforest.client.model.tileentity.UrGhastTrophyModel", "body");

    private SkullEyeRenderer() {}

    /** A cube and the parts below a searched part that lead to it, outermost first. */
    // This private search result owns its read-only chain and is never compared by value.
    @SuppressWarnings("ArrayRecordComponent")
    private record FoundCube(ModelPart.Cube cube, ModelPart[] chain) {

        float depth() {
            return cube.maxZ - cube.minZ;
        }

        float height() {
            return cube.maxY - cube.minY;
        }

        float volume() {
            return width() * height() * depth();
        }

        float width() {
            return cube.maxX - cube.minX;
        }
    }

    /**
     * How a Heads-mod head model carries eyes authored for its mob's part: from the head part, down
     * {@code headsChain} to the head's main cube, then the mob's main cube mapped onto it
     * (front-face centers matched, scaled by the smaller of the width and height ratios), then back
     * up {@code mobChain} to the mob's eye part.
     */
    // These private, read-only chains replay live model transforms; placement equality is unused.
    @SuppressWarnings("ArrayRecordComponent")
    private record Placement(
            ModelPart[] headsChain,
            float headsX,
            float headsY,
            float headsZ,
            float scale,
            float mobX,
            float mobY,
            float mobZ,
            ModelPart[] mobChain) {

        void apply(PoseStack pose) {
            for (ModelPart part : headsChain) {
                part.translateAndRotate(pose);
            }
            pose.translate(headsX, headsY, headsZ);
            pose.scale(scale, scale, scale);
            pose.translate(-mobX, -mobY, -mobZ);
            for (int i = mobChain.length - 1; i >= 0; i--) {
                ModelPart part = mobChain[i];
                if (part.xRot != 0F || part.yRot != 0F || part.zRot != 0F) {
                    pose.mulPose(
                            new Quaternionf()
                                    .rotationZYX(part.zRot, part.yRot, part.xRot)
                                    .invert());
                }
                pose.translate(
                        -part.x / PIXELS_PER_BLOCK,
                        -part.y / PIXELS_PER_BLOCK,
                        -part.z / PIXELS_PER_BLOCK);
            }
        }
    }

    /**
     * Drop the fitted placements; called on every renderer rebuild, which replaces the head and mob
     * models.
     */
    public static void clearCaches() {
        PLACEMENTS.clear();
    }

    /**
     * Fit eyes authored on {@code entity}'s part {@code token} to the Heads-mod head part {@code
     * head}, or {@code null} when either model lacks what the fit needs.
     */
    @Nullable
    private static Placement fit(ModelPart head, ResourceLocation entity, String token) {
        LivingEntity sample = ModelPartVocabulary.sampleFor(entity);
        EntityRenderer<?> renderer =
                sample == null
                        ? null
                        : Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(sample);
        if (!(renderer instanceof LivingEntityRenderer<?, ?> livingRenderer)) {
            return null;
        }
        EntityModel<?> mobModel = livingRenderer.getModel();
        String cubePart = SkullEyeState.shape(entity).cubePart();
        Attachment attachment =
                Resolvers.forModel(mobModel).resolve(mobModel, cubePart == null ? token : cubePart);
        ModelPart mobPart = attachment == null ? null : attachment.part();
        FoundCube mob = mobPart == null ? null : largestCube(mobPart, new ArrayList<>());
        FoundCube heads = largestCube(head, new ArrayList<>());
        if (mob == null || heads == null || mob.width() <= 0F || mob.height() <= 0F) {
            return null;
        }
        float scale = Math.min(heads.width() / mob.width(), heads.height() / mob.height());
        return new Placement(
                heads.chain(),
                (heads.cube().minX + heads.cube().maxX) / 2F / PIXELS_PER_BLOCK,
                (heads.cube().minY + heads.cube().maxY) / 2F / PIXELS_PER_BLOCK,
                heads.cube().minZ / PIXELS_PER_BLOCK,
                scale,
                (mob.cube().minX + mob.cube().maxX) / 2F / PIXELS_PER_BLOCK,
                (mob.cube().minY + mob.cube().maxY) / 2F / PIXELS_PER_BLOCK,
                mob.cube().minZ / PIXELS_PER_BLOCK,
                mob.chain());
    }

    /**
     * {@code type}'s nearest {@value #HEAD_FIELD} field holding a {@link ModelPart}, made
     * accessible.
     */
    private static Optional<Field> headField(Class<?> type) {
        for (Class<?> c = type; c != null && c != SkullModelBase.class; c = c.getSuperclass()) {
            try {
                String fieldName = TROPHY_HEAD_FIELDS.getOrDefault(c.getName(), HEAD_FIELD);
                Field field = c.getDeclaredField(fieldName);
                if (field.getType() == ModelPart.class) {
                    field.setAccessible(true);
                    return Optional.of(field);
                }
            } catch (NoSuchFieldException ignored) {
                // Look in the superclass.
            } catch (RuntimeException failure) {
                ClientIntegrationFailures.warnOnce(
                        "Head models", "head part lookup", type.getName(), failure);
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    /**
     * The head part of a model eyes can attach to, or {@code null} for any other head model (the
     * dragon's).
     */
    @Nullable
    private static ModelPart headPart(Model model) {
        if (model instanceof SkullModel skull) {
            return skull.head;
        }
        if (model instanceof PiglinHeadModel piglin) {
            return piglin.head;
        }
        Optional<Field> field =
                HEAD_FIELDS.computeIfAbsent(model.getClass(), SkullEyeRenderer::headField);
        try {
            return field.isPresent() ? (ModelPart) field.get().get(model) : null;
        } catch (ReflectiveOperationException failure) {
            ClientIntegrationFailures.warnOnce(
                    "Head models", "head part lookup", model.getClass().getName(), failure);
            return null;
        }
    }

    /** Hydra has a layout authored directly in trophy model space. */
    private static boolean usesFit(Block block, ResourceLocation entity, boolean trophy) {
        return trophy
                ? !SkullEyeState.HYDRA_TROPHY_LAYOUT.equals(entity)
                : BuiltInRegistries.BLOCK
                        .getKey(block)
                        .getNamespace()
                        .equals(SkullEyeState.HEADS_NAMESPACE);
    }

    /**
     * The largest cube in {@code part} and its descendants, with the parts below {@code part} that
     * lead to it; {@code path} holds those leading to {@code part} itself.
     */
    @Nullable
    private static FoundCube largestCube(ModelPart part, List<ModelPart> path) {
        FoundCube best = null;
        for (ModelPart.Cube cube : part.cubes) {
            FoundCube found = new FoundCube(cube, path.toArray(new ModelPart[0]));
            if (best == null || found.volume() > best.volume()) {
                best = found;
            }
        }
        for (ModelPart child : part.children.values()) {
            path.add(child);
            FoundCube found = largestCube(child, path);
            path.remove(path.size() - 1);
            if (found != null && (best == null || found.volume() > best.volume())) {
                best = found;
            }
        }
        return best;
    }

    /** Whether eyes of {@code entity}'s kind of head may show on this client now. */
    @Contract("null -> false")
    private static boolean mayShow(@Nullable ResourceLocation entity) {
        return entity != null && ClientEyeConfigs.eyesVisible(entity);
    }

    /**
     * The cached fit for eyes on {@code entity}'s part {@code token} drawn by the head {@code
     * model}.
     */
    @Nullable
    private static Placement placement(
            Model model, ModelPart head, ResourceLocation entity, String token) {
        return PLACEMENTS
                .computeIfAbsent(model, m -> new HashMap<>())
                .computeIfAbsent(
                        token,
                        t -> {
                            Placement fitted = fit(head, entity, t);
                            if (fitted == null) {
                                ClientIntegrationFailures.warnOnce(
                                        "Head models",
                                        "eye placement (no cube to fit eyes by)",
                                        entity + " " + t,
                                        null);
                            }
                            return Optional.ofNullable(fitted);
                        })
                .orElse(null);
    }

    /**
     * Draw the current placed head's or head item's eyes, if it has any to show, with {@code pose}
     * in the space {@code model} was just drawn in and the head's {@code packedLight}.
     *
     * @param pose the pose stack in the head model's space
     * @param bufferSource the buffers to draw into
     * @param packedLight the head's packed light
     * @param model the head model just drawn
     */
    public static void render(
            PoseStack pose, MultiBufferSource bufferSource, int packedLight, SkullModelBase model) {
        render(pose, bufferSource, packedLight, model, false);
    }

    /**
     * Draw a trophy in Twilight Forest's model space.
     *
     * @param pose the pose stack in the trophy model's space
     * @param bufferSource the buffers to draw into
     * @param packedLight the trophy's packed light
     * @param model the trophy model just drawn
     */
    public static void renderTrophy(
            PoseStack pose, MultiBufferSource bufferSource, int packedLight, Model model) {
        render(pose, bufferSource, packedLight, model, true);
    }

    // Head factories supply helper/snapshot together; headPart is queried only after a presentation
    // exists.
    @SuppressWarnings("NullAway")
    private static void render(
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            Model model,
            boolean trophy) {
        ClientEyeRuntime.DrawContext draw = ClientEyeRuntime.currentDraw();
        if (draw.block() == null && draw.item() == null) {
            return;
        }
        BlockEntity skull = draw.block();
        ItemStack stack = draw.item();
        if (skull != null) {
            if (!SkullEyeState.hasEyes(skull)) {
                return;
            }
            Block block = skull.getBlockState().getBlock();
            ResourceLocation entity = SkullEyeState.entityFor(block);
            if (!mayShow(entity)) {
                return;
            }
            PresentationEyes eyes = ClientEyeRuntime.skullEyes(skull, entity);
            ModelPart head = eyes == null ? null : headPart(model);
            if (eyes != null && head != null) {
                eyes.markRendered(ClientEyeRuntime.clientTicks());
                renderEyes(
                        pose,
                        bufferSource,
                        packedLight,
                        model,
                        head,
                        usesFit(block, entity, trophy),
                        entity,
                        eyes.helper,
                        eyes.eyes,
                        eyes.snapshot.properties(),
                        draw.partialTick());
            }
        } else if (stack != null && stack.getItem() instanceof BlockItem item) {
            ResourceLocation entity = SkullEyeState.entityFor(stack);
            if (!mayShow(entity)) {
                return;
            }
            PresentationEyes.Draw itemDraw = ClientEyeRuntime.itemDraw(stack);
            PresentationEyes framed = itemDraw.eyes();
            ClientEyeRuntime.RestingHead resting =
                    framed == null ? ClientEyeRuntime.restingHead(stack, entity) : null;
            ModelPart head = framed == null && resting == null ? null : headPart(model);
            if (head == null || (framed == null && resting == null)) {
                return;
            }
            boolean fitted = usesFit(item.getBlock(), entity, trophy);
            if (framed != null) {
                renderEyes(
                        pose,
                        bufferSource,
                        packedLight,
                        model,
                        head,
                        fitted,
                        entity,
                        framed.helper,
                        framed.eyes,
                        framed.properties,
                        itemDraw.partialTick());
            } else {
                renderEyes(
                        pose,
                        bufferSource,
                        packedLight,
                        model,
                        head,
                        fitted,
                        entity,
                        resting.helper(),
                        null,
                        resting.snapshot().properties(),
                        itemDraw.partialTick());
            }
        }
    }

    /**
     * Draw the eyes of {@code helper}'s heads, the ones the head shows, on the model's {@code head}
     * part, each simulated by its entry in {@code eyes}, or at rest when {@code eyes} is {@code
     * null}; a head that needs fitting ({@code fittedModel}) moves each part's eyes through its
     * {@link Placement} and skips any part it couldn't fit.
     */
    private static void renderEyes(
            PoseStack pose,
            MultiBufferSource bufferSource,
            int packedLight,
            Model model,
            ModelPart head,
            boolean fittedModel,
            ResourceLocation entity,
            HeadInfo helper,
            @Nullable GooglyTracker.EyeInfo[][] eyes,
            AppearanceOverride overrides,
            float partialTick) {
        pose.pushPose();
        head.translateAndRotate(pose);
        SkullEyeState.HeadShape shape = SkullEyeState.shape(entity);
        for (int part = 0; part < helper.getHeadCount(); part++) {
            Placement placement = null;
            if (fittedModel && shape.fitted()) {
                placement = placement(model, head, entity, helper.getAttachToken(part));
                if (placement == null) {
                    continue;
                }
            }
            pose.pushPose();
            if (placement != null) {
                placement.apply(pose);
            }
            if (fittedModel) {
                pose.translate(0F, 0F, shape.faceOffset());
            }
            GooglyEyeRenderer.renderHead(
                    pose,
                    bufferSource,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    eyes == null ? null : eyes[part],
                    helper,
                    overrides,
                    part,
                    partialTick);
            pose.popPose();
        }
        pose.popPose();
    }
}
