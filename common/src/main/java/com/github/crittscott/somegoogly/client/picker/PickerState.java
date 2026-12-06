package com.github.crittscott.somegoogly.client.picker;

import static com.github.crittscott.somegoogly.config.EyeConfigModel.AGE_ADULT;
import static com.github.crittscott.somegoogly.config.EyeConfigModel.AGE_BABY;

import com.github.crittscott.somegoogly.client.platform.ClientNetworking;
import com.github.crittscott.somegoogly.client.render.resolver.EyeAttachmentResolver;
import com.github.crittscott.somegoogly.config.ClientEyeConfigs;
import com.github.crittscott.somegoogly.config.EyeConfigModel.HeadConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.Variant;
import com.github.crittscott.somegoogly.eye.EyeDefinition;
import com.github.crittscott.somegoogly.eye.EyePlacement;
import com.github.crittscott.somegoogly.network.PickerFreezePacket;
import com.github.crittscott.somegoogly.picker.PickerFreezeService;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import javax.annotation.Nullable;

/**
 * In-world eye-placement authoring state, driven by the {@code /sg} CLI and the keyboard picker,
 * which share this state. Creative operators only; works in single-player and from a remote client
 * alike — the operations that touch the server (mob freezing, export) go through the C2S picker
 * packets and are re-authorized server-side. Workflow: choose a mob, pick a part to use as the
 * coordinate frame, shape a <i>current eye</i> (position / rotation / properties), then save it to
 * a flat, numbered <i>eye list</i>. Re-select a saved eye to adjust it in place; export sends the
 * list, grouped by part, to the server to be written into the world datapack.
 *
 * <p>Client-only singleton (static state). Each saved eye remembers its own attach part, so the
 * list can span multiple parts; export regroups by part into heads.
 */
public final class PickerState {

    /** The {@link #selectedIndex} of a draft that is new and unsaved. */
    public static final int NO_SELECTION = -1;

    private static final DraftSession DRAFTS = new DraftSession();

    private static boolean active = false;
    private static WeakReference<LivingEntity> target = new WeakReference<>(null);

    private static List<String> parts = new ArrayList<>();
    private static int partIndex = 0;

    /**
     * The placement variants of the mob currently being edited (1-based to the user); always at
     * least one. Reassigned by {@link #lockOn()} to point at the chosen species and age's retained
     * draft, so saves land directly in that entity's retained draft.
     */
    private static List<DraftVariant> variants = new ArrayList<>(List.of(new DraftVariant()));

    /** Index into {@link #variants} of the variant currently being edited. */
    private static int variantIndex = 0;

    /**
     * The eye being shaped right now, or {@code null} when no draft is being authored — the empty
     * state. A never-configured mob (and a variant whose eyes are all deleted) sits here with no
     * draft, so the preview/HUD show nothing until {@code /sg create} (or {@code select}) starts
     * one. See {@link #clearDraft()}.
     */
    @Nullable private static EyeDraft currentEye = null;

    /** The part token used as the placement frame, or {@code null} for {@code none}. */
    @Nullable private static String currentPart = null;

    /**
     * Index into the current variant's eye list that {@code save} writes back to, or {@link
     * #NO_SELECTION} to append.
     */
    private static int selectedIndex = NO_SELECTION;

    private PickerState() {}

    /**
     * One retained draft with its complete species and life-stage identity.
     *
     * @param key the key that identifies the draft
     * @param variants the variants
     */
    public record Draft(DraftKey key, List<DraftVariant> variants) {}

    /**
     * The species and life stage whose placements a draft describes.
     *
     * @param type the type
     * @param baby whether the draft is for the baby life stage
     */
    public record DraftKey(ResourceLocation type, boolean baby) {
        /**
         * The datapack age selector for this draft.
         *
         * @return the baby or adult age selector
         */
        public String age() {
            return baby ? AGE_BABY : AGE_ADULT;
        }
    }

    /** Retained picker drafts and selection, independent of crosshair and renderer lookup. */
    public static final class DraftSession {
        /** Creates the draft session. */
        public DraftSession() {}

        private final Map<DraftKey, Draft> authored = new LinkedHashMap<>();
        @Nullable private Draft current;

        /** Forget every retained arrangement and the current selection. */
        public void clear() {
            authored.clear();
            current = null;
        }

        /**
         * The selected draft, or null before selection and after clearing.
         *
         * @return the selected draft, or {@code null}
         */
        @Nullable
        public Draft current() {
            return current;
        }

        /**
         * Committed nonempty arrangements grouped by entity type and authored age.
         *
         * @return the committed configs by entity type, then age selector
         */
        public Map<ResourceLocation, Map<String, RuntimeConfig>> exports() {
            Map<ResourceLocation, Map<String, RuntimeConfig>> out = new LinkedHashMap<>();
            for (Draft draft : authored.values()) {
                RuntimeConfig config = toConfig(draft.variants());
                if (!config.variants.isEmpty()) {
                    out.computeIfAbsent(draft.key().type(), type -> new LinkedHashMap<>())
                            .put(draft.key().age(), config);
                }
            }
            return out;
        }

        /**
         * Resolve eye {@code f}'s flat cross-target to a within-head index, or {@link
         * EyePlacement#NO_CROSS_TARGET} when it has none, is out of range, points at itself, or
         * points at an eye on a different part (cross-eye is same-head only).
         */
        private static int resolveCrossTarget(DraftVariant dv, int f, int[] withinHead) {
            int flat = dv.eyes.get(f).eye.crossTarget;
            if (flat < 0 || flat >= dv.eyes.size() || flat == f) {
                return EyePlacement.NO_CROSS_TARGET;
            }
            ListedEye self = dv.eyes.get(f);
            ListedEye target = dv.eyes.get(flat);
            if (self.part == null || !self.part.equals(target.part)) {
                return EyePlacement.NO_CROSS_TARGET;
            }
            return withinHead[flat];
        }

        /**
         * Select this species and age, seeding its arrangement only on its first selection.
         *
         * @param type the entity type
         * @param baby whether the baby life stage is authored
         * @param seed supplies the starting arrangement on first selection
         * @return the selected draft
         */
        public Draft select(
                ResourceLocation type, boolean baby, Supplier<List<DraftVariant>> seed) {
            DraftKey key = new DraftKey(type, baby);
            current = authored.computeIfAbsent(key, identity -> new Draft(identity, seed.get()));
            return current;
        }

        /**
         * Group a draft's variants by part into heads, dropping any variant that ended up with no
         * eyes.
         */
        private static RuntimeConfig toConfig(List<DraftVariant> draftVariants) {
            RuntimeConfig config = new RuntimeConfig();
            config.enabled = true;
            config.variants = new ArrayList<>();
            for (DraftVariant dv : draftVariants) {
                // Pre-pass: each eye's index within its own part group (= its on-disk within-head
                // index), so a cross-target given as a flat list index can be translated to what
                // the runtime uses.
                int[] withinHead = withinHeadIndices(dv);

                LinkedHashMap<String, HeadConfig> grouped = new LinkedHashMap<>();
                for (int f = 0; f < dv.eyes.size(); f++) {
                    ListedEye le = dv.eyes.get(f);
                    if (le.part == null) {
                        continue;
                    }
                    HeadConfig head =
                            grouped.computeIfAbsent(
                                    le.part,
                                    t -> {
                                        HeadConfig h = new HeadConfig(t);
                                        h.eyes = new ArrayList<>();
                                        return h;
                                    });
                    head.eyes.add(le.eye.toDefinition(resolveCrossTarget(dv, f, withinHead)));
                }
                if (grouped.isEmpty()) {
                    continue; // skip empty arrangements rather than export a variant with no eyes
                }
                Variant variant = new Variant();
                variant.weight = dv.weight;
                variant.heads = new ArrayList<>(grouped.values());
                config.variants.add(variant);
            }
            return config;
        }

        /**
         * For each eye in {@code dv}, its 0-based index within its own part group ({@code -1} for
         * no part).
         */
        private static int[] withinHeadIndices(DraftVariant dv) {
            int[] within = new int[dv.eyes.size()];
            Map<String, Integer> perPartCount = new LinkedHashMap<>();
            for (int f = 0; f < dv.eyes.size(); f++) {
                String part = dv.eyes.get(f).part;
                if (part == null) {
                    within[f] = -1;
                    continue;
                }
                int c = perPartCount.getOrDefault(part, 0);
                within[f] = c;
                perPartCount.put(part, c + 1);
            }
            return within;
        }
    }

    /**
     * One weighted placement arrangement being authored: its relative weight plus its own eye list.
     */
    public static final class DraftVariant {
        /** Creates the draft variant. */
        public DraftVariant() {}

        /** The variant's saved eyes, in flat authoring order. */
        public final List<ListedEye> eyes = new ArrayList<>();
        /** Relative weight among the draft's variants. */
        public double weight = 1.0;
    }

    /** One saved eye plus the part token it attaches to. */
    public static final class ListedEye {
        /** The saved eye. */
        public EyeDraft eye;
        /** The part token the eye attaches to. */
        public String part;

        /**
         * Pair an eye with the part it attaches to.
         *
         * @param part the part token the eye attaches to
         * @param eye the eye's draft
         */
        public ListedEye(String part, EyeDraft eye) {
            this.part = part;
            this.eye = eye;
        }
    }

    /** Turn the picker on (so the preview/gizmo render); choosing a mob is a separate step. */
    public static void activate() {
        active = true;
    }

    /**
     * Committed drafts grouped by species and age for age-preserving bulk export.
     *
     * @return the committed configs by entity type, then age selector
     */
    public static Map<ResourceLocation, Map<String, RuntimeConfig>> authoredConfigs() {
        return DRAFTS.exports();
    }

    /**
     * Drop the live draft, returning to the empty authoring state (no current eye, nothing
     * selected). The preview/HUD then show only the saved eyes, so a variant with zero saved eyes
     * looks empty rather than sprouting a phantom unsaved eye. Authoring resumes on {@code
     * create}/{@code select}.
     */
    public static void clearDraft() {
        currentEye = null;
        selectedIndex = NO_SELECTION;
    }

    /** The CLI {@code part none} op. */
    public static void clearPart() {
        currentPart = null;
    }

    /**
     * The CLI {@code create x y z} op: start a fresh current eye at the given position.
     *
     * @param x the eye's X offset from the attach joint
     * @param y the eye's Y offset from the attach joint
     * @param z the eye's Z offset from the attach joint
     */
    public static void createEye(float x, float y, float z) {
        currentEye = new EyeDraft();
        currentEye.position[0] = x;
        currentEye.position[1] = y;
        currentEye.position[2] = z;
        selectedIndex = NO_SELECTION;
    }

    /**
     * The life stage of the selected draft, or null before any selection.
     *
     * @return the draft's age selector, or {@code null}
     */
    @Nullable
    public static String currentDraftAge() {
        Draft draft = DRAFTS.current();
        return draft == null ? null : draft.key().age();
    }

    /**
     * The live draft eye, or {@code null} in the empty state. Mutate via the {@code set*} ops.
     *
     * @return the draft eye, or {@code null}
     */
    @Nullable
    public static EyeDraft currentEye() {
        return currentEye;
    }

    /**
     * Eyes saved in the current variant.
     *
     * @return the number of saved eyes
     */
    public static int currentEyeCount() {
        return currentEyes().size();
    }

    /**
     * Borrowed view of the current variant's eye list. Rendering and feedback callers must not
     * mutate the returned list or its entries.
     *
     * @return the current variant's saved eyes
     */
    public static List<ListedEye> currentEyes() {
        return currentVariant().eyes;
    }

    /**
     * The part token used as the placement frame, or {@code null} for {@code none}.
     *
     * @return the current part token, or {@code null}
     */
    @Nullable
    public static String currentPart() {
        return currentPart;
    }

    /**
     * The variant currently being edited (never null; the list always holds at least one).
     *
     * @return the current variant
     */
    public static DraftVariant currentVariant() {
        return variants.get(variantIndex);
    }

    /**
     * Move through the chosen model's part list by a signed offset, wrapping at both ends. Positive
     * values move toward the next part; negative values move toward the previous part.
     *
     * @param dir how many parts to move, signed
     */
    public static void cyclePart(int dir) {
        if (parts.isEmpty()) {
            return;
        }
        partIndex = Math.floorMod(partIndex + dir, parts.size());
        currentPart = parts.get(partIndex);
    }

    /**
     * Copy the saved eye at 1-based {@code oneBased} into the draft, adopting its part; false if
     * out of range.
     */
    private static boolean copyToDraft(int oneBased) {
        ListedEye listed = eyeAt(oneBased);
        if (listed == null) {
            return false;
        }
        currentEye = listed.eye.copy();
        currentPart = listed.part;
        syncPartIndex();
        return true;
    }

    /** Flat cross target {@code target} once the eye at {@code deleted} is gone. */
    private static int crossTargetAfterDelete(int target, int deleted) {
        if (target == deleted) {
            return EyePlacement.NO_CROSS_TARGET;
        }
        return target > deleted ? target - 1 : target;
    }

    /** Turn the picker off and release the frozen mob; the authored drafts stay in memory. */
    public static void deactivate() {
        active = false;
        unlock();
    }

    /**
     * The CLI {@code delete <n>} op (1-based): remove an eye from the current variant. Cross
     * targets are flat list indexes, so every later eye's target moves down one and a target on the
     * deleted eye is cleared.
     *
     * @param oneBased the eye's 1-based index
     * @return false if the index is out of range
     */
    public static boolean delete(int oneBased) {
        List<ListedEye> eyes = currentEyes();
        int idx = oneBased - 1;
        if (idx < 0 || idx >= eyes.size()) {
            return false;
        }
        eyes.remove(idx);
        for (ListedEye listed : eyes) {
            listed.eye.crossTarget = crossTargetAfterDelete(listed.eye.crossTarget, idx);
        }
        if (currentEye != null) {
            currentEye.crossTarget = crossTargetAfterDelete(currentEye.crossTarget, idx);
        }
        if (selectedIndex == idx) {
            clearDraft(); // the edited eye is gone; return to no-draft rather than a phantom
        } else if (selectedIndex > idx) {
            selectedIndex--;
        }
        if (eyes.isEmpty()) {
            clearDraft(); // zero eyes is a real state — no auto-vivified draft
        }
        return true;
    }

    /**
     * The CLI {@code variant del <n>} op (1-based). Refuses to remove the last variant (there is
     * always at least one). Returns false if out of range or it would empty the list.
     *
     * @param oneBased the variant's 1-based index
     * @return true if the variant was removed
     */
    public static boolean deleteVariant(int oneBased) {
        int idx = oneBased - 1;
        if (idx < 0 || idx >= variants.size() || variants.size() <= 1) {
            return false;
        }
        variants.remove(idx);
        if (variantIndex >= idx) {
            variantIndex = Math.max(0, variantIndex - 1);
        }
        clearDraft();
        return true;
    }

    /**
     * The CLI {@code dupe <n>} op (1-based): copy a saved eye into a fresh unsaved draft — like
     * {@code select}, but nothing is selected, so the next {@code save} appends instead of
     * overwriting. Adopts the source eye's part; replaces any existing unsaved draft.
     *
     * @param oneBased the saved eye's 1-based index
     * @return false if the index is out of range
     */
    public static boolean dupe(int oneBased) {
        if (!copyToDraft(oneBased)) {
            return false;
        }
        selectedIndex = NO_SELECTION;
        return true;
    }

    /** The saved eye at 1-based {@code oneBased}, or {@code null} if out of range. */
    @Nullable
    private static ListedEye eyeAt(int oneBased) {
        List<ListedEye> eyes = currentEyes();
        int idx = oneBased - 1;
        return idx < 0 || idx >= eyes.size() ? null : eyes.get(idx);
    }

    /**
     * Ask the server to hold the mob still while it's edited. The freeze itself — NoAi capture,
     * restore, crash-proofing — is server-owned ({@code PickerFreezeService}, reached via {@link
     * PickerFreezePacket}), so it works from a remote client and is undone even if this client
     * disappears; the client only requests.
     */
    private static void freeze(LivingEntity clientEntity) {
        send(PickerFreezePacket.freeze(clientEntity.getUUID()));
    }

    /**
     * Whether the picker is on (preview layers, HUD, and keybinds all key off this).
     *
     * @return true while the picker is on
     */
    public static boolean isActive() {
        return active;
    }

    /**
     * Whether the picker is active and {@code entity} is the mob it currently targets.
     *
     * @param entity the entity being rendered
     * @return true if the picker is on and targets that entity
     */
    public static boolean isActiveTarget(LivingEntity entity) {
        return active && entity == target.get();
    }

    /**
     * Choose the entity under the crosshair and return localized status feedback.
     *
     * @return feedback naming the chosen mob, or why none was chosen
     */
    public static Component lockOn() {
        Minecraft mc = Minecraft.getInstance();
        Entity looked = mc.crosshairPickEntity;
        if (!(looked instanceof LivingEntity living)) {
            return Component.translatable("somegoogly.command.picker.choose_look_at_mob");
        }
        ModelPartVocabulary vocabulary = ModelPartVocabulary.forEntity(living);
        if (vocabulary == null) {
            return Component.translatable("somegoogly.command.picker.choose_unsupported_model");
        }

        ResourceLocation newType = BuiltInRegistries.ENTITY_TYPE.getKey(living.getType());

        unfreeze(); // release a previously frozen mob, if any
        target = new WeakReference<>(living);
        parts = new ArrayList<>(vocabulary.tokens());
        partIndex = 0;
        currentPart = parts.get(0); // tokens is non-empty (checked above)
        // Switch to this entity's own draft, so each mob keeps its saved eyes across switches and
        // exportall can emit them all. On first sighting, seed from the mob's existing (synced)
        // config so editing an existing placement starts from it rather than a blank slate; a
        // never-configured mob gets an empty draft. The retained draft (computeIfAbsent) wins on
        // re-choose, so in-session edits aren't lost.
        boolean baby = living.isBaby();
        variants =
                DRAFTS.select(newType, baby, () -> seedDraft(newType, baby, vocabulary)).variants();
        variantIndex = 0;
        // Start empty: saved eyes (if any) show, but no phantom draft until create/select.
        clearDraft();
        freeze(living);
        int kept = totalEyeCount();
        if (kept == 0) {
            return Component.translatable(
                    "somegoogly.command.picker.choose_success", newType, parts.size());
        }
        return Component.translatable(
                kept == 1
                        ? "somegoogly.command.picker.choose_success_one_eye"
                        : "somegoogly.command.picker.choose_success_many_eyes",
                newType,
                kept,
                parts.size());
    }

    /**
     * The CLI {@code variant new} op: append a fresh empty variant and switch to it. Returns its
     * 1-based index.
     *
     * @return the new variant's 1-based index
     */
    public static int newVariant() {
        variants.add(new DraftVariant());
        variantIndex = variants.size() - 1;
        clearDraft();
        return variantIndex + 1;
    }

    /**
     * Index into {@link #parts()} of the current placement-frame part.
     *
     * @return the current part's 0-based index
     */
    public static int partIndex() {
        return partIndex;
    }

    /**
     * Borrowed view of the chosen mob's selectable part tokens in enumeration order. Callers must
     * not mutate the returned backing list.
     *
     * @return the chosen mob's part tokens
     */
    public static List<String> parts() {
        return parts;
    }

    /**
     * Reset picker state to its construction state on disconnect, <b>without sending anything</b> —
     * the connection may already be gone, and the server's own logout handling ({@link
     * PickerFreezeService#unfreeze}) releases any frozen mob regardless.
     *
     * <p>The authored drafts go too, along with {@link #targetType()}. They were authored against —
     * and seeded from — the server we're leaving, and {@code export} would happily send them to the
     * next server we join, writing one world's eye configs into another's datapack.
     */
    public static void resetOnDisconnect() {
        active = false;
        target = new WeakReference<>(null);
        parts = new ArrayList<>();
        partIndex = 0;
        DRAFTS.clear();
        variants = new ArrayList<>(List.of(new DraftVariant()));
        variantIndex = 0;
        currentPart = null;
        clearDraft();
    }

    /**
     * Save the current eye: overwrite the selected slot in place, or append a new one if none is
     * selected. Returns false if there is no part to attach to. After an append the new eye becomes
     * selected, so an immediate re-save updates it rather than duplicating it.
     *
     * @return true if the eye was saved
     */
    public static boolean save() {
        if (currentPart == null || currentEye == null) {
            return false;
        }
        List<ListedEye> eyes = currentEyes();
        if (selectedIndex >= 0 && selectedIndex < eyes.size()) {
            ListedEye le = eyes.get(selectedIndex);
            le.part = currentPart;
            le.eye = currentEye.copy();
        } else {
            eyes.add(new ListedEye(currentPart, currentEye.copy()));
            selectedIndex = eyes.size() - 1;
        }
        return true;
    }

    /**
     * Build a fresh draft for a mob being chosen for the first time this session. Seeds from its
     * synced config for the given age ({@link ClientEyeConfigs}) so editing an existing placement
     * starts from it; returns a single empty variant when the mob has no usable config. Attach
     * tokens are canonicalized to the model's enumeration vocabulary (e.g. a bare {@code "head"}
     * snaps to its full path {@code "root/head"}), so the seeded draft, HUD, and export all speak
     * the same token the part picker shows.
     */
    private static List<DraftVariant> seedDraft(
            ResourceLocation type, boolean baby, ModelPartVocabulary vocabulary) {
        RuntimeConfig config = ClientEyeConfigs.get(type, baby);
        List<DraftVariant> seeded = new ArrayList<>();
        if (config != null && config.enabled) {
            for (Variant v : config.variants) {
                DraftVariant dv = new DraftVariant();
                dv.weight = v.weight;
                for (HeadConfig head : v.heads) {
                    String part = vocabulary.canonicalize(head.attachPoint);
                    int headStart = dv.eyes.size();
                    for (EyeDefinition def : head.eyes) {
                        dv.eyes.add(new ListedEye(part, EyeDraft.fromDefinition(def)));
                    }
                    // Translate each eye's on-disk within-head cross-target back to a flat draft
                    // index.
                    for (int e = 0; e < head.eyes.size(); e++) {
                        int within = head.eyes.get(e).placement().crossTarget();
                        if (within >= 0 && within < head.eyes.size()) {
                            dv.eyes.get(headStart + e).eye.crossTarget = headStart + within;
                        }
                    }
                }
                seeded.add(dv);
            }
        }
        if (seeded.isEmpty()) {
            seeded.add(new DraftVariant());
        }
        return seeded;
    }

    /**
     * The CLI {@code select <n>} op (1-based): load a saved eye from the current variant for
     * adjustment.
     *
     * @param oneBased the saved eye's 1-based index
     * @return false if the index is out of range
     */
    public static boolean select(int oneBased) {
        if (!copyToDraft(oneBased)) {
            return false;
        }
        selectedIndex = oneBased - 1;
        return true;
    }

    /**
     * The saved eyes a preview draws: those with a part, except the selected one, shown live as the
     * draft.
     *
     * @return the saved eyes the preview draws
     */
    public static List<ListedEye> previewEyes() {
        List<ListedEye> eyes = currentEyes();
        List<ListedEye> preview = new ArrayList<>(eyes.size());
        for (int i = 0; i < eyes.size(); i++) {
            ListedEye listed = eyes.get(i);
            if (i != selectedIndex && listed.part != null) {
                preview.add(listed);
            }
        }
        return preview;
    }

    /**
     * Index of the saved eye being edited, or {@link #NO_SELECTION}.
     *
     * @return the selected eye's 0-based index
     */
    public static int selectedIndex() {
        return selectedIndex;
    }

    /**
     * The CLI {@code variant <n>} op (1-based): switch to a variant for editing; false if out of
     * range.
     *
     * @param oneBased the variant's 1-based index
     * @return true if the variant was selected
     */
    public static boolean selectVariant(int oneBased) {
        int idx = oneBased - 1;
        if (idx < 0 || idx >= variants.size()) {
            return false;
        }
        variantIndex = idx;
        clearDraft();
        return true;
    }

    /** Send a picker request if a connection exists (guards races around disconnect). */
    private static void send(PickerFreezePacket packet) {
        if (Minecraft.getInstance().getConnection() != null) {
            ClientNetworking.sendToServer(packet);
        }
    }

    /**
     * Set the current draft eye's configured cornea RGB channels.
     *
     * @param r the red channel
     * @param g the green channel
     * @param b the blue channel
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setCorneaColor(float r, float g, float b) {
        currentEye.corneaColors = new float[] {r, g, b};
    }

    /**
     * The CLI {@code properties crosstarget <n>} op: point the current eye's cross-eye behavior at
     * the eye at 1-based list index {@code oneBased} ({@code <= 0} clears it). The target must be a
     * <i>different</i> eye that shares the current part — cross-eye is same-head only. Returns
     * false if out of range, the edited eye itself, or on a different part.
     *
     * @param oneBased the target eye's 1-based index, or {@code <= 0} to clear
     * @return true if the target was set or cleared
     */
    public static boolean setCrossTarget(int oneBased) {
        if (currentEye == null) {
            return false;
        }
        if (oneBased <= 0) {
            currentEye.crossTarget = EyePlacement.NO_CROSS_TARGET;
            return true;
        }
        int idx = oneBased - 1;
        ListedEye target = eyeAt(oneBased);
        if (target == null
                || idx == selectedIndex
                || currentPart == null
                || !currentPart.equals(target.part)) {
            return false;
        }
        currentEye.crossTarget = idx;
        return true;
    }

    /**
     * Thickness multiplier along the look axis (1 = standard).
     *
     * @param v the new depth multiplier
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setDepth(float v) {
        currentEye.depth = v;
    }

    /**
     * Set the current draft eye's overall scale.
     *
     * @param v the new eye scale
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setEyeScale(float v) {
        currentEye.eyeScale = v;
    }

    /**
     * Set whether the current draft eye renders full-bright.
     *
     * @param v true to make the eye glow
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setGlow(boolean v) {
        currentEye.glows = v;
    }

    /**
     * Set the current draft eye's configured iris RGB channels.
     *
     * @param r the red channel
     * @param g the green channel
     * @param b the blue channel
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setIrisColor(float r, float g, float b) {
        currentEye.irisColors = new float[] {r, g, b};
    }

    /**
     * Set the current draft eye's iris scale.
     *
     * @param v the new pupil size relative to the eye
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setIrisScale(float v) {
        currentEye.irisScale = v;
    }

    /**
     * The CLI {@code part <name>} op; false if no such part. The typed token is suffix-matched
     * against the enumerated path tokens, so a bare leaf (e.g. {@code head}) selects {@code
     * root/body/head}; the selected {@code currentPart} is the full canonical path it matched.
     *
     * @param token the typed part name or path suffix
     * @return true if a part matched
     */
    public static boolean setPartByName(String token) {
        for (int i = 0; i < parts.size(); i++) {
            if (EyeAttachmentResolver.pathMatches(token, parts.get(i))) {
                partIndex = i;
                currentPart = parts.get(i);
                return true;
            }
        }
        return false;
    }

    /**
     * The CLI {@code part <number>} op (1-based); false if out of range.
     *
     * @param oneBased the part's 1-based index
     * @return true if the part was selected
     */
    public static boolean setPartByNumber(int oneBased) {
        int idx = oneBased - 1;
        if (idx < 0 || idx >= parts.size()) {
            return false;
        }
        partIndex = idx;
        currentPart = parts.get(idx);
        return true;
    }

    /**
     * The CLI {@code move x y z} op: set absolute position; an empty value leaves that axis
     * unchanged.
     *
     * @param x the new X offset from the attach joint
     * @param y the new Y offset from the attach joint
     * @param z the new Z offset from the attach joint
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setPosition(Optional<Float> x, Optional<Float> y, Optional<Float> z) {
        x.ifPresent(v -> currentEye.position[0] = v);
        y.ifPresent(v -> currentEye.position[1] = v);
        z.ifPresent(v -> currentEye.position[2] = v);
    }

    /**
     * The CLI {@code rot inclination azimuth} op; an empty value leaves that angle unchanged.
     *
     * @param inclination the angle from the part's +Y axis, in degrees
     * @param azimuth the angle from the part's +X axis, in degrees
     */
    // Shaping commands call requireDraft before this operation.
    @SuppressWarnings("NullAway")
    public static void setRotation(Optional<Float> inclination, Optional<Float> azimuth) {
        inclination.ifPresent(v -> currentEye.inclination = v);
        azimuth.ifPresent(v -> currentEye.azimuth = v);
    }

    /**
     * The CLI {@code variant weight <w>} op: set the current variant's relative weight.
     *
     * @param w the new relative weight
     */
    public static void setVariantWeight(double w) {
        currentVariant().weight = w;
    }

    private static void syncPartIndex() {
        if (currentPart == null) {
            return;
        }
        for (int i = 0; i < parts.size(); i++) {
            if (EyeAttachmentResolver.pathMatches(currentPart, parts.get(i))) {
                partIndex = i;
                return;
            }
        }
    }

    /**
     * The mob currently being edited, or {@code null} when none is chosen or it has been unloaded.
     *
     * @return the targeted mob, or {@code null}
     */
    @Nullable
    public static LivingEntity target() {
        return target.get();
    }

    /**
     * The selected draft's entity type, or {@code null} before any mob has been chosen.
     *
     * @return the draft's entity type, or {@code null}
     */
    @Nullable
    public static ResourceLocation targetType() {
        Draft draft = DRAFTS.current();
        return draft == null ? null : draft.key().type();
    }

    /**
     * Build the runtime config for the mob being edited, grouped by part into heads (for export).
     *
     * @return the runtime config built from the current variants
     */
    public static RuntimeConfig toConfig() {
        return DraftSession.toConfig(variants);
    }

    /**
     * Eyes saved across all variants (the export guard).
     *
     * @return the total number of saved eyes
     */
    public static int totalEyeCount() {
        int n = 0;
        for (DraftVariant v : variants) {
            n += v.eyes.size();
        }
        return n;
    }

    /** Ask the server to release this player's frozen mob (restores its pre-picker NoAi). */
    private static void unfreeze() {
        send(PickerFreezePacket.unfreeze());
    }

    /** Stop targeting and release the frozen mob; the saved eye list is kept in memory. */
    public static void unlock() {
        unfreeze();
        target = new WeakReference<>(null);
    }

    /**
     * How many placement-variant drafts the current editing session holds.
     *
     * @return the number of variants
     */
    public static int variantCount() {
        return variants.size();
    }

    /**
     * Index into {@link #variants()} of the variant being edited.
     *
     * @return the current variant's 0-based index
     */
    public static int variantIndex() {
        return variantIndex;
    }

    /**
     * Borrowed view of the variants being authored for the chosen mob. Callers must not mutate the
     * list or its elements; use the variant operations instead.
     *
     * @return the chosen mob's draft variants
     */
    public static List<DraftVariant> variants() {
        return variants;
    }
}
