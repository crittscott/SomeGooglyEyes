package com.github.crittscott.somegoogly.client.picker;

import com.github.crittscott.somegoogly.client.compat.ClientIntegrationFailures;
import com.github.crittscott.somegoogly.client.compat.GeckoCompat;
import com.github.crittscott.somegoogly.client.compat.IceAndFireCompat;
import com.github.crittscott.somegoogly.client.render.resolver.EyeAttachmentResolver;
import com.github.crittscott.somegoogly.client.render.resolver.Resolvers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.AgeableMobRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.UnaryOperator;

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
     * model parts (or Ice and Fire CE's Uranus boxes) or else its GeckoLib bones, or {@code null}
     * when neither yields any.
     *
     * @param living the entity whose model is read
     * @return the model's part vocabulary, or {@code null}
     */
    @Nullable
    public static ModelPartVocabulary forEntity(LivingEntity living) {
        EntityRenderer<?, ?> renderer =
                Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(living);
        Object model =
                renderer instanceof LivingEntityRenderer<?, ?, ?> livingRenderer
                        ? modelFor(livingRenderer, living)
                        : IceAndFireCompat.model(renderer, living);
        if (model != null) {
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
     * The model {@code renderer} draws {@code living} with. An age-swapping renderer holds separate
     * adult and baby models and only selects one while rendering, so its current model reflects
     * whichever entity it drew last.
     *
     * @param renderer the mob's renderer
     * @param living the mob being rendered
     * @return the adult or baby model {@code renderer} uses for {@code living}
     */
    // Minecraft 26.1.2 deprecates AgeableMobRenderer, yet vanilla's age-swapping renderers still
    // extend it, and its separate adult and baby models are what this lookup must choose between.
    @SuppressWarnings("deprecation")
    public static EntityModel<?> modelFor(
            LivingEntityRenderer<?, ?, ?> renderer, LivingEntity living) {
        if (renderer instanceof AgeableMobRenderer<?, ?, ?> ageable) {
            return living.isBaby() ? ageable.babyModel : ageable.adultModel;
        }
        return renderer.getModel();
    }

    /**
     * Resolve a type through a throwaway client entity so export-all does not depend on nearby
     * mobs.
     *
     * @param id the entity type's registry id
     * @return the type's part vocabulary, or {@code null} when it has none
     */
    @Nullable
    public static ModelPartVocabulary forType(Identifier id) {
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
     * A client entity for inspecting a type's model, or null when no sample can be created.
     *
     * @param id the behavior's identifier
     * @return a client-side living entity of that type, or {@code null} if none can be made
     */
    @Nullable
    public static LivingEntity sampleFor(Identifier id) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && id.equals(BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PLAYER))) {
            return minecraft.player;
        }
        ClientLevel level = minecraft.level;
        if (level == null) {
            return null;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(id);
        try {
            return type.create(level, EntitySpawnReason.COMMAND) instanceof LivingEntity living
                    ? living
                    : null;
        } catch (RuntimeException | LinkageError constructionFailed) {
            ClientIntegrationFailures.warnOnce(
                    "entity factory", "sample construction", id.toString(), constructionFailed);
            return null;
        }
    }
}
