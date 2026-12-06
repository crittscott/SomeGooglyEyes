package com.github.crittscott.somegoogly.client.picker;

import com.github.crittscott.somegoogly.client.compat.ClientIntegrationFailures;
import com.github.crittscott.somegoogly.client.compat.GeckoCompat;
import com.github.crittscott.somegoogly.client.compat.SpellbooksCompat;
import com.github.crittscott.somegoogly.client.render.resolver.EyeAttachmentResolver;
import com.github.crittscott.somegoogly.client.render.resolver.Resolvers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

/**
 * The picker's single view of a living model's attachment vocabulary. It composes ordinary model
 * resolvers and the optional GeckoLib bridge so choosing, draft seeding, and bulk export enumerate
 * and canonicalize tokens by the same policy.
 */
public final class ModelPartVocabulary {

    private final UnaryOperator<String> canonicalizer;
    private final List<String> tokens;

    private ModelPartVocabulary(List<String> tokens, UnaryOperator<String> canonicalizer) {
        this.tokens = List.copyOf(tokens);
        this.canonicalizer = canonicalizer;
    }

    /**
     * The attachable part vocabulary of {@code living}'s current model, from its vanilla-style
     * model parts or else its GeckoLib bones, or {@code null} when neither yields any.
     *
     * @param living the entity whose model is read
     * @return the model's part vocabulary, or {@code null}
     */
    @Nullable
    public static ModelPartVocabulary forEntity(LivingEntity living) {
        EntityRenderer<?> renderer =
                Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
        LivingEntityRenderer<?, ?> nested = SpellbooksCompat.vanillaRenderer(renderer);
        if (nested != null) {
            renderer = nested;
        }
        if (renderer instanceof LivingEntityRenderer<?, ?> livingRenderer) {
            EntityModel<?> model = livingRenderer.getModel();
            EyeAttachmentResolver resolver = Resolvers.forModel(model);
            List<String> tokens = resolver.enumerateParts(model);
            if (!tokens.isEmpty()) {
                return new ModelPartVocabulary(
                        tokens, token -> resolver.canonicalToken(model, token));
            }
        }

        List<String> bones = List.copyOf(GeckoCompat.enumerate(renderer, living));
        return bones.isEmpty()
                ? null
                : new ModelPartVocabulary(bones, token -> canonicalizeEnumerated(bones, token));
    }

    /**
     * Resolve a type through a throwaway client entity so export-all does not depend on nearby
     * mobs.
     *
     * @param id the entity type's registry id
     * @return the type's part vocabulary, or {@code null} when it has none
     */
    @Nullable
    public static ModelPartVocabulary forType(ResourceLocation id) {
        LivingEntity sample = sampleFor(id);
        return sample == null ? null : forEntity(sample);
    }

    /**
     * The canonical attach token for {@code token}.
     *
     * @param token an attach token as typed or stored
     * @return its canonical form, or {@code token} itself when it has none
     */
    public String canonicalize(String token) {
        return canonicalizer.apply(token);
    }

    /**
     * The model's attachable part tokens, in selection order.
     *
     * @return the part tokens
     */
    public List<String> tokens() {
        return tokens;
    }

    private static String canonicalizeEnumerated(List<String> tokens, String storedToken) {
        for (String token : tokens) {
            if (token.equals(storedToken)) {
                return token;
            }
        }
        String match = null;
        for (String token : tokens) {
            if (!EyeAttachmentResolver.pathMatches(storedToken, token)) {
                continue;
            }
            if (match != null) {
                return storedToken;
            }
            match = token;
        }
        return match != null ? match : storedToken;
    }

    /**
     * A throwaway client entity of type {@code id}, never added to the level, whose renderer gives
     * the type's model; the local player for the player type, {@code null} outside a level or for a
     * non-living type.
     *
     * @param id the entity type's registry id
     * @return a sample entity of that type, or {@code null}
     */
    @Nullable
    public static LivingEntity sampleFor(ResourceLocation id) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && id.equals(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PLAYER))) {
            return minecraft.player;
        }
        ClientLevel level = minecraft.level;
        if (level == null) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
        try {
            return type.create(level) instanceof LivingEntity living ? living : null;
        } catch (RuntimeException | LinkageError constructionFailed) {
            ClientIntegrationFailures.warnOnce(
                    "entity factory", "sample construction", id.toString(), constructionFailed);
            return null;
        }
    }
}
