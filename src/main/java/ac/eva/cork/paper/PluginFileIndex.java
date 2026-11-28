package ac.eva.cork.paper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.jar.JarFile;
import java.util.stream.Stream;

import io.papermc.paper.plugin.provider.type.PluginFileType;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * Maps the jars in the plugins directory to the plugin names declared in their
 * {@code paper-plugin.yml} or {@code plugin.yml}. Names are read with the same
 * precedence Paper uses and cached per jar until its size or modification time changes.
 */
public final class PluginFileIndex {
    private static final String JAR_EXTENSION = ".jar";

    private final Path pluginsDirectory;
    private final Logger logger;
    private final Map<Path, IndexedJar> indexedJars = new ConcurrentHashMap<>();

    public PluginFileIndex(Path pluginsDirectory, Logger logger) {
        this.pluginsDirectory = pluginsDirectory;
        this.logger = logger;
    }

    public List<String> pluginNames() {
        return scan().stream()
                .map(PluginJar::name)
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    /**
     * Returns every jar in the plugins directory whose declared name matches
     * {@code pluginName}, ignoring case. More than one result means the name is
     * ambiguous and the caller should ask for a file name instead.
     */
    public List<Path> filesNamed(String pluginName) {
        return scan().stream()
                .filter(jar -> jar.name().equalsIgnoreCase(pluginName))
                .map(PluginJar::path)
                .toList();
    }

    private List<PluginJar> scan() {
        List<Path> jars;
        try (Stream<Path> files = Files.list(this.pluginsDirectory)) {
            jars = files.filter(path -> path.getFileName().toString().endsWith(JAR_EXTENSION))
                    .filter(Files::isRegularFile)
                    .toList();
        } catch (IOException ex) {
            this.logger.warn("failed to list plugins directory {}", this.pluginsDirectory, ex);
            return List.of();
        }

        this.indexedJars.keySet().retainAll(Set.copyOf(jars));
        return jars.stream()
                .map(this::describe)
                .filter(Objects::nonNull)
                .toList();
    }

    private @Nullable PluginJar describe(Path jar) {
        BasicFileAttributes attributes;
        try {
            attributes = Files.readAttributes(jar, BasicFileAttributes.class);
        } catch (IOException ex) {
            this.logger.debug("skipping unreadable plugin file {}", jar, ex);
            return null;
        }

        IndexedJar indexed = this.indexedJars.get(jar);
        if (indexed == null || !indexed.matches(attributes)) {
            indexed = new IndexedJar(attributes.lastModifiedTime(), attributes.size(), readPluginName(jar));
            this.indexedJars.put(jar, indexed);
        }

        return indexed.pluginName() == null ? null : new PluginJar(jar, indexed.pluginName());
    }

    private @Nullable String readPluginName(Path jar) {
        try (JarFile jarFile = new JarFile(jar.toFile())) {
            PluginFileType<?, ?> type = PluginFileType.guessType(jarFile);
            return type == null ? null : type.getConfig(jarFile).getName();
        } catch (Exception ex) {
            this.logger.debug("could not read plugin metadata from {}", jar, ex);
            return null;
        }
    }

    private record PluginJar(Path path, String name) {}

    private record IndexedJar(FileTime modified, long size, @Nullable String pluginName) {
        boolean matches(BasicFileAttributes attributes) {
            return this.modified.equals(attributes.lastModifiedTime()) && this.size == attributes.size();
        }
    }
}
