package com.github.crittscott.somegoogly.picker;

import static com.github.crittscott.somegoogly.config.EyeConfigModel.AGE_ADULT;

import com.github.crittscott.somegoogly.SomeGooglyCommon;
import com.github.crittscott.somegoogly.config.EyeConfigLimits;
import com.github.crittscott.somegoogly.config.EyeConfigModel.ConfigFile;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfig;
import com.github.crittscott.somegoogly.config.EyeConfigModel.RuntimeConfigSet;
import com.github.crittscott.somegoogly.config.EyeConfigReloadListener;
import com.github.crittscott.somegoogly.config.ServerEyeConfigs;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.util.InclusiveRange;
import net.minecraft.world.level.storage.LevelResource;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * Server-side half of {@code /sg export} (reached via {@code PickerExportPacket}): validates a
 * client-authored eye config, writes it as canonical datapack JSON into the world's {@code
 * somegoogly-picker} pack, and reloads datapacks as {@code /reload} does so it persists and
 * re-syncs through the normal path. Owning this on the server is what lets a remote client export.
 *
 * <p>The payload is <b>never trusted</b>: the entity id must parse and exist in the entity registry
 * (clients cannot supply an arbitrary unregistered id). Identifier syntax itself does not guarantee
 * filesystem containment; {@link EyeConfigReloadListener#eyeFile} constructs a path without
 * checking it. Renderer-excluded entity kinds are refused, and the config must decode through
 * {@code RuntimeConfig.CODEC} — whose fields are all required, so a malformed or wrong-typed
 * payload is rejected outright rather than decoding to an empty config — and contain at least one
 * usable eye. The declared version is resolved from the <b>server's</b> loaded mod version — the
 * one that matters for its datapack; client and server versions may legally differ (see {@link
 * ConfigFile#exportVersion}).
 *
 * <p>Every attempt passes the export throttles in {@link PickerGate#tryExport} before codec work,
 * and a success arms the longer per-player cooldown, since each one triggers a full datapack
 * reload. Picker use is very intermittent, so the brief reload lag and waits are acceptable. All
 * entry points run on the server thread.
 */
public final class PickerExportService {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String PACK_NAME = "somegoogly-picker";

    private PickerExportService() {}

    /**
     * Validate and perform one export. Returns localized feedback for the requesting player; the
     * caller ({@code PickerExportPacket}) has already authorized the sender.
     *
     * @param server the server to export on
     * @param playerId the requesting player's UUID
     * @param typeId the entity type being exported
     * @param age the age name, adult or baby
     * @param configNbt the edited definition, encoded as NBT
     * @return feedback for the requesting player
     */
    // A validated nonempty authored age survives overlay, so this export always has a file.
    @SuppressWarnings("NullAway")
    public static Component export(
            MinecraftServer server,
            UUID playerId,
            Identifier typeId,
            String age,
            CompoundTag configNbt) {
        Component throttled = PickerGate.tryExport(server, playerId);
        if (throttled != null) {
            return throttled;
        }
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(typeId)) {
            return Component.translatable(
                    "somegoogly.command.picker.export_rejected_unknown_type", typeId.toString());
        }
        if (ServerEyeConfigs.isExcluded(typeId)) {
            return Component.translatable("somegoogly.command.picker.export_rejected_ender_dragon");
        }
        RuntimeConfig config =
                RuntimeConfig.CODEC.parse(NbtOps.INSTANCE, configNbt).result().orElse(null);
        if (config == null) {
            return Component.translatable(
                    "somegoogly.command.picker.export_rejected_malformed_payload");
        }
        // Draft tokens arrive already canonical (the picker authors in its enumeration vocabulary).
        RuntimeConfig pruned = RuntimeConfig.pruned(config, UnaryOperator.identity());
        if (pruned == null) {
            return Component.translatable(
                    "somegoogly.command.picker.export_rejected_no_usable_eyes");
        }
        EyeConfigLimits.Issue limitsError = EyeConfigLimits.validateRuntimeConfig(pruned);
        if (limitsError != null) {
            return Component.translatable(
                    "somegoogly.command.picker.export_rejected_unsafe_payload",
                    limitsError.message());
        }
        Component syncRefusal = syncRefusal(typeId, age, pruned);
        if (syncRefusal != null) {
            return syncRefusal;
        }
        Optional<String> version = ConfigFile.exportVersion(typeId.getNamespace());
        if (version.isEmpty()) {
            return Component.translatable(
                    "somegoogly.command.picker.export_rejected_unknown_namespace",
                    typeId.getNamespace());
        }
        String versionDeclaration = version.get();

        Path packDir = server.getWorldPath(LevelResource.DATAPACK_DIR).resolve(PACK_NAME);
        Path target = EyeConfigReloadListener.eyeFile(packDir, typeId);

        // A datapack file shadows the whole entity definition, so retain all untouched age buckets.
        ConfigFile file =
                ConfigFile.overlay(
                        ServerEyeConfigs.all().get(typeId),
                        Map.of(age, pruned),
                        versionDeclaration,
                        UnaryOperator.identity());

        try {
            file.writeJson(target);
            Path meta = packDir.resolve("pack.mcmeta");
            if (!Files.exists(meta)) {
                writePackMetadata(meta);
            }
        } catch (IOException e) {
            SomeGooglyCommon.LOGGER.error(
                    "Failed to write picker export for {} to {}", typeId, target, e);
            return Component.translatable(
                    "somegoogly.command.picker.export_failed", String.valueOf(e.getMessage()));
        }

        PickerGate.exportSucceeded(server, playerId);
        ServerPlayer player = server.getPlayerList().getPlayer(playerId);
        SomeGooglyCommon.LOGGER.info(
                "Picker export by {} ({}) for {}; forcing datapack reload",
                player != null ? player.getGameProfile().name() : "unknown",
                playerId,
                typeId);
        // Already on the server thread. Vanilla's /reload picks up a first export's new pack, then
        // re-reads the datapacks and re-syncs them to every client.
        server.getCommands()
                .performPrefixedCommand(
                        server.createCommandSourceStack().withSuppressedOutput(), "reload");
        return Component.translatable(
                "somegoogly.command.picker.export_success", typeId.toString(), PACK_NAME);
    }

    /**
     * Why the installed definitions with this export applied could not be synchronized, or {@code
     * null} if they can. The reload listener would refuse such a set, leaving the export on disk
     * with no effect until a restart loads no definitions at all, so it has to be refused before
     * anything is written.
     */
    @Nullable
    private static Component syncRefusal(Identifier typeId, String age, RuntimeConfig authored) {
        Map<Identifier, RuntimeConfigSet> next = new HashMap<>(ServerEyeConfigs.all());
        next.put(typeId, withAge(next.get(typeId), age, authored));
        EyeConfigLimits.Issue refusal = ServerEyeConfigs.packetFor(next).refusal();
        return refusal == null
                ? null
                : Component.translatable(
                        "somegoogly.command.picker.export_rejected_unsafe_payload",
                        refusal.message());
    }

    /** {@code base} with its adult or baby config replaced by {@code authored}. */
    private static RuntimeConfigSet withAge(
            @Nullable RuntimeConfigSet base, String age, RuntimeConfig authored) {
        RuntimeConfigSet set = new RuntimeConfigSet();
        if (base != null) {
            set.adult = base.adult;
            set.baby = base.baby;
            set.any = base.any;
        }
        if (AGE_ADULT.equals(age)) {
            set.adult = authored;
        } else {
            set.baby = authored;
        }
        return set;
    }

    /**
     * Write the export pack's {@code pack.mcmeta} through vanilla's data pack metadata codec,
     * declaring exactly the running game's data pack format.
     */
    private static void writePackMetadata(Path meta) throws IOException {
        PackFormat format = SharedConstants.getCurrentVersion().packVersion(PackType.SERVER_DATA);
        PackMetadataSection pack =
                new PackMetadataSection(
                        Component.translatable("somegoogly.pack.picker_description"),
                        new InclusiveRange<>(format, format));
        MetadataSectionType<PackMetadataSection> section =
                PackMetadataSection.forPackType(PackType.SERVER_DATA);
        JsonObject json = new JsonObject();
        json.add(section.name(), section.codec().encodeStart(JsonOps.INSTANCE, pack).getOrThrow());
        Files.writeString(meta, GSON.toJson(json) + "\n");
    }
}
