// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class IntegrationSettings {
    private static final Logger LOGGER = LogManager.getLogger("Soul Catcher Plus Compat");
    private static final String MANIFEST = "/soulcatcherplus_compat.integrations.json";

    private IntegrationSettings() {}

    // Use Forge's discovery list in the Mixin phase, before the runtime ModList exists.
    private static final class State {
        private static final Map<String, Integration> INTEGRATIONS = load();
    }

    static Map<String, Integration> integrations() { return State.INTEGRATIONS; }

    static boolean enabled(String id) {
        Integration integration = integrations().get(id);
        return integration != null && integration.enabled();
    }

    static String idForMod(String modId) {
        for (Map.Entry<String, Integration> entry : integrations().entrySet()) {
            if (entry.getValue().definition.modIds.contains(modId)) return entry.getKey();
        }
        return null;
    }

    static boolean hasDisabledInstalledIntegration() {
        for (Integration integration : integrations().values()) {
            if (integration.modId != null && !integration.configured) return true;
        }
        return false;
    }

    static void register(String id, Runnable registration) {
        if (!enabled(id)) return;
        try {
            registration.run();
        } catch (RuntimeException | LinkageError error) {
            LOGGER.warn("Compat [{}]: adapter registration failed. Some features may be unavailable; disable this integration and restart if needed.", id, error);
        }
    }

    private static Map<String, Integration> load() {
        Map<String, Definition> definitions = readManifest();
        Path config = FMLPaths.CONFIGDIR.get().resolve("soulcatcherplus-compat.properties");
        Properties properties = readConfig(config, definitions);
        Map<String, Integration> result = new LinkedHashMap<>();
        for (Map.Entry<String, Definition> entry : definitions.entrySet()) {
            String id = entry.getKey();
            Definition definition = entry.getValue();
            String installed = installedMod(definition);
            boolean configured = readSwitch(properties, id);
            result.put(id, new Integration(definition, installed, configured));
        }
        return result;
    }

    private static Map<String, Definition> readManifest() {
        try (InputStream input = IntegrationSettings.class.getResourceAsStream(MANIFEST)) {
            if (input == null) throw new IOException("Missing " + MANIFEST);
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                return new Gson().fromJson(reader, new TypeToken<LinkedHashMap<String, Definition>>() {}.getType());
            }
        } catch (IOException | RuntimeException error) {
            LOGGER.error("Unable to read the Compat integration manifest; skipping integrations", error);
            return java.util.Collections.emptyMap();
        }
    }

    private static Properties readConfig(Path config, Map<String, Definition> definitions) {
        Properties settings = new Properties();
        try {
            if (Files.notExists(config)) {
                Files.createDirectories(config.getParent());
                List<String> lines = new ArrayList<>();
                lines.add("# Disable one Soul Catcher Plus integration by setting it to false, then restart Minecraft.");
                for (String id : definitions.keySet()) lines.add(id + "=true");
                Files.write(config, lines, StandardCharsets.UTF_8, StandardOpenOption.CREATE_NEW);
            }
            try (Reader reader = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                settings.load(reader);
            }
        } catch (IOException | IllegalArgumentException error) {
            LOGGER.warn("Unable to read {}; using default integration settings", config, error);
            settings.clear();
        }
        return settings;
    }

    private static boolean readSwitch(Properties properties, String id) {
        String value = properties.getProperty(id, "true").trim();
        if ("false".equalsIgnoreCase(value)) return false;
        if (!"true".equalsIgnoreCase(value)) LOGGER.warn("Compat [{}]: expected true or false, got {}; using true", id, value);
        return true;
    }

    private static String installedMod(Definition definition) {
        LoadingModList discovery = FMLLoader.getLoadingModList();
        if (discovery == null) return null;
        var installed = discovery.getMods();
        for (var mod : installed) {
            if (definition.modIds.contains(mod.getModId())) {
                return mod.getModId() + " " + mod.getVersion();
            }
        }
        return null;
    }

    static final class Definition {
        List<String> modIds;
        List<String> mixins;
        List<String> client;
    }

    static final class Integration {
        final Definition definition;
        final String modId;
        final boolean configured;

        Integration(Definition definition, String modId, boolean configured) {
            this.definition = definition;
            this.modId = modId;
            this.configured = configured;
        }

        boolean enabled() { return configured && modId != null; }
    }
}
