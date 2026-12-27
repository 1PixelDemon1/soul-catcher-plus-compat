// SPDX-License-Identifier: MIT
package dev.soulcatcherplus.addon.compat;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Select optional mixins before Mixin tries to prepare their target classes. */
public final class CompatMixinPlugin implements IMixinConfigPlugin {
    private static final Logger LOGGER = LogManager.getLogger("Soul Catcher Plus Compat");
    private final Map<String, Boolean> available = new HashMap<>();
    private String mixinPackage;

    @Override public void onLoad(String packageName) {
        mixinPackage = packageName.endsWith(".") ? packageName : packageName + ".";
    }

    @Override
    public List<String> getMixins() {
        List<String> enabled = new ArrayList<>();
        for (Map.Entry<String, IntegrationSettings.Integration> entry : IntegrationSettings.integrations().entrySet()) {
            String id = entry.getKey();
            IntegrationSettings.Integration integration = entry.getValue();
            if (!integration.enabled()) {
                LOGGER.info("Compat [{}]: {}", id, integration.configured ? "mod absent" : "disabled in config");
                continue;
            }

            List<String> candidates = new ArrayList<>(integration.definition.mixins);
            if (net.fabricmc.loader.api.FabricLoader.getInstance().getEnvironmentType() == net.fabricmc.api.EnvType.CLIENT) candidates.addAll(integration.definition.client);
            int start = enabled.size();
            for (String mixin : candidates) {
                if (hasTarget(mixin)) enabled.add(mixin);
                else LOGGER.warn("Compat [{}]: skipped {} because none of its target classes could be read", id, mixin);
            }
            LOGGER.info("Compat [{}]: enabled ({}), selected {}/{} mixins for this side",
                id, integration.modId, enabled.size() - start, candidates.size());
        }
        return enabled;
    }

    private boolean hasTarget(String mixin) {
        String resource = "/" + classResource(mixinPackage + mixin);
        try (InputStream input = CompatMixinPlugin.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Missing " + resource);
            ClassNode code = new ClassNode();
            new ClassReader(input).accept(code, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            if (code.invisibleAnnotations == null) return false;
            for (AnnotationNode annotation : code.invisibleAnnotations) {
                if (!"Lorg/spongepowered/asm/mixin/Mixin;".equals(annotation.desc) || annotation.values == null) continue;
                for (int i = 0; i < annotation.values.size(); i += 2) {
                    Object name = annotation.values.get(i);
                    if (!"targets".equals(name) && !"value".equals(name)) continue;
                    for (Object target : (List<?>) annotation.values.get(i + 1)) {
                        String className = target instanceof Type ? ((Type) target).getClassName() : target.toString();
                        if (available.computeIfAbsent(className, CompatMixinPlugin::targetExists)) return true;
                    }
                }
            }
        } catch (IOException | IllegalArgumentException error) {
            LOGGER.warn("Unable to inspect optional Compat mixin {}", mixin, error);
        }
        return false;
    }

    // Class resources can be inspected without defining or transforming target classes.
    private static boolean targetExists(String name) {
        return CompatMixinPlugin.class.getClassLoader().getResource(classResource(name)) != null;
    }

    private static String classResource(String name) {
        return name.replace('.', '/') + ".class";
    }

    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }
    @Override public void acceptTargets(Set<String> ownTargets, Set<String> otherTargets) {}
    @Override public void preApply(String target, ClassNode code, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode code, String mixin, IMixinInfo info) {}
}
