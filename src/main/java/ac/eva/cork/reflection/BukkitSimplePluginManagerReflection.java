package ac.eva.cork.reflection;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.SimplePluginManager;

@SuppressWarnings({"removal", "unchecked"})
public final class BukkitSimplePluginManagerReflection {
    private BukkitSimplePluginManagerReflection() {}

    public static SimpleCommandMap getSimpleCommandMap() {
        SimplePluginManager pluginManager = (SimplePluginManager) Bukkit.getPluginManager();
        try {
            Field commandMapField = SimplePluginManager.class.getDeclaredField("commandMap");
            commandMapField.setAccessible(true);

            return (SimpleCommandMap) commandMapField.get(pluginManager);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static Map<String, Command> getSimpleKnownCommands(SimpleCommandMap commandMap) {
        try {
            Field knownCommandsField = SimpleCommandMap.class.getDeclaredField("knownCommands");
            knownCommandsField.setAccessible(true);

            return (Map<String, Command>) knownCommandsField.get(commandMap);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static List<Plugin> getSimpleManagerPlugins() {
        SimplePluginManager pluginManager = (SimplePluginManager) Bukkit.getPluginManager();
        try {
            Field pluginsField = SimplePluginManager.class.getDeclaredField("plugins");
            pluginsField.setAccessible(true);

            return (List<Plugin>) pluginsField.get(pluginManager);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static Map<String, Plugin> getSimpleManagerLookupNames() {
        SimplePluginManager pluginManager = (SimplePluginManager) Bukkit.getPluginManager();
        try {
            Field lookupNamesField = SimplePluginManager.class.getDeclaredField("lookupNames");
            lookupNamesField.setAccessible(true);

            return (Map<String, Plugin>) lookupNamesField.get(pluginManager);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
