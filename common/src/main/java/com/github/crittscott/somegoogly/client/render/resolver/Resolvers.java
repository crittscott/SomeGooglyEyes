package com.github.crittscott.somegoogly.client.render.resolver;

import com.github.crittscott.somegoogly.client.compat.ThirdPartyModelWraps;

import net.minecraft.client.model.EntityModel;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Picks the first {@link EyeAttachmentResolver} that handles a given model. Order matters: the
 * third-party box-toolkit resolvers come first (their models keep geometry outside the vanilla part
 * tree), and {@link RootModelResolver} is the catch-all last.
 */
public final class Resolvers {

    /**
     * Attach points resolved once per (model instance, token) and replayed every frame, shared by
     * every resolver. A datapack reload must <b>not</b> clear this (new configs change which token
     * is asked for, not what a token names inside a model); {@link #clearCaches} clears it when the
     * models are replaced.
     */
    static final ModelMemo<EntityModel<?>, Attachment> ATTACHMENTS = new ModelMemo<>();

    // Which resolver handles a given model instance, and its whole-model wrap, never change for
    // that instance's life. The resolvers are stateless singletons and the wraps are plain
    // transforms, neither holding a reference back to any model, so weak keys alone are enough here
    // (unlike ModelMemo's cached values, nothing pins a stale model alive).
    private static final Map<EntityModel<?>, Binding> BY_MODEL = new WeakHashMap<>();

    private static final EyeAttachmentResolver ROOT = new RootModelResolver();
    private static final List<EyeAttachmentResolver> SPECIALIZED =
            List.of(
                    AdvancedModelBoxResolver.citadel(),
                    AdvancedModelBoxResolver.uranus(),
                    new LLibraryResolver());

    private Resolvers() {}

    /**
     * A model instance's resolver and the whole-model transform it applies outside its part tree,
     * if any.
     */
    private record Binding(
            EyeAttachmentResolver resolver, ThirdPartyModelWraps.@Nullable Entry wholeModel) {}

    /**
     * The log names of the reflected model families whose library this client found and could bind
     * to.
     * @return the available families' log names
     */
    public static List<String> availableFamilies() {
        List<String> families = new ArrayList<>();
        for (EyeAttachmentResolver r : SPECIALIZED) {
            if (r instanceof ReflectedBoxResolver reflected && reflected.available()) {
                families.add(reflected.familyLabel());
            }
        }
        return families;
    }

    /**
     * Drop every model-keyed cache. Call when the models themselves are replaced — a client
     * resource reload rebuilds each renderer and its model, so every cached part, box, and chain
     * then points into a dead model. Weak keys alone are not enough: a Citadel/LLibrary box holds
     * its model, so those entries keep their own key alive (see {@link ModelMemo}).
     */
    public static void clearCaches() {
        ATTACHMENTS.clear();
        BY_MODEL.clear();
        ROOT.clearModelCache();
        for (EyeAttachmentResolver r : SPECIALIZED) {
            r.clearModelCache();
        }
    }

    private static Binding bind(EntityModel<?> model) {
        return new Binding(findResolver(model), ThirdPartyModelWraps.wholeModel(model));
    }

    private static EyeAttachmentResolver findResolver(EntityModel<?> model) {
        for (EyeAttachmentResolver r : SPECIALIZED) {
            if (r.handles(model)) {
                return r;
            }
        }
        return ROOT;
    }

    /**
     * The specialized resolver for this model, or the root-model resolver.
     * @param model the entity model being rendered
     * @return the resolver bound to the model
     */
    public static EyeAttachmentResolver forModel(EntityModel<?> model) {
        return BY_MODEL.computeIfAbsent(model, Resolvers::bind).resolver();
    }

    /**
     * The whole-model transform outside this model's part tree, or {@code null}.
     * @param model the entity model being rendered
     * @return the model's whole-model wrap, or {@code null} if it has none
     */
    public static ThirdPartyModelWraps.@Nullable Entry wholeModelWrap(EntityModel<?> model) {
        return BY_MODEL.computeIfAbsent(model, Resolvers::bind).wholeModel();
    }
}
