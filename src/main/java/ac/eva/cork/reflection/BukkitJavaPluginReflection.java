package ac.eva.cork.reflection;

import java.io.File;
import java.lang.reflect.Field;

import org.bukkit.plugin.java.JavaPlugin;

public final class BukkitJavaPluginReflection {
    private BukkitJavaPluginReflection() {}

    public static File getPluginFile(JavaPlugin plugin) {
        try {
            Field fileField = JavaPlugin.class.getDeclaredField("file");
            fileField.setAccessible(true);

            return (File) fileField.get(plugin);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
