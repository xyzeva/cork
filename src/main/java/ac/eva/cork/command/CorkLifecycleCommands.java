package ac.eva.cork.command;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.annotations.Permission;

import ac.eva.cork.CorkPlugin;
import ac.eva.cork.CorkStyling;
import ac.eva.cork.paper.PluginFileIndex;
import ac.eva.cork.reflection.BukkitJavaPluginReflection;

public final class CorkLifecycleCommands {
    private final CorkPlugin plugin;
    private final PluginFileIndex pluginFileIndex;

    public CorkLifecycleCommands(CorkPlugin plugin, PluginFileIndex pluginFileIndex) {
        this.plugin = plugin;
        this.pluginFileIndex = pluginFileIndex;
    }

    @Command("cork load <plugin>")
    @Permission("cork.load")
    public void corkLoad(CommandSender sender, @Argument(value = "plugin", suggestions = "pluginFiles") String target) {
        List<Path> namedFiles = this.pluginFileIndex.filesNamed(target);
        if (namedFiles.size() > 1) {
            String fileNames = namedFiles.stream()
                    .map(path -> path.getFileName().toString())
                    .collect(Collectors.joining(", "));
            sender.sendMessage(CorkStyling.PREFIX
                    .append(Component.text("multiple files declare plugin"))
                    .appendSpace()
                    .append(Component.text(target, CorkStyling.PRIMARY_COLOR))
                    .append(Component.text(" (%s), use the file name instead".formatted(fileNames))));
            return;
        }

        Path pluginFile = namedFiles.isEmpty()
                ? this.plugin.getPluginsDirectory().resolve(target)
                : namedFiles.getFirst();
        if (!Files.isRegularFile(pluginFile)) {
            sender.sendMessage(CorkStyling.PREFIX.append(Component.text("no plugin or plugin file found with that name")));
            return;
        }

        loadPluginWithFeedback(sender, pluginFile);
    }

    @Command("cork unload <plugin>")
    @Permission("cork.unload")
    public void corkUnload(CommandSender sender, @Argument(value = "plugin", suggestions = "plugins") String pluginName) {
        Plugin targetPlugin = Bukkit.getPluginManager().getPlugin(pluginName);
        if (targetPlugin == null) {
            sender.sendMessage(CorkStyling.PREFIX.append(Component.text("plugin doesn't exist or isn't loaded")));
            return;
        }

        if (targetPlugin == this.plugin) {
            sender.sendMessage(CorkStyling.PREFIX
                    .append(Component.text("sadly, the jvm doesn't like cork doing actions to itself. sorry!")));
            return;
        }

        Bukkit.getGlobalRegionScheduler().run(this.plugin, task -> unloadWithFeedback(sender, targetPlugin));
    }

    @Command("cork reload <plugin>")
    @Permission("cork.reload")
    public void corkReload(CommandSender sender, @Argument(value = "plugin", suggestions = "plugins") String pluginName) {
        Plugin targetPlugin = Bukkit.getPluginManager().getPlugin(pluginName);
        if (targetPlugin == null) {
            sender.sendMessage(CorkStyling.PREFIX
                    .append(Component.text("failed to find plugin to reload, is the plugin not already loaded? use /cork load <plugin> for that.")));
            return;
        }

        if (targetPlugin == this.plugin) {
            sender.sendMessage(CorkStyling.PREFIX
                    .append(Component.text("sadly, the jvm doesn't like cork doing actions to itself. sorry!")));
            return;
        }

        if (!(targetPlugin instanceof JavaPlugin targetJavaPlugin)) {
            this.plugin.getSLF4JLogger().warn("plugin wasn't a java plugin, not sure how this happened (class={})", targetPlugin.getClass());
            sender.sendMessage(CorkStyling.PREFIX
                    .append(Component.text("plugin isn't a java plugin? check your console for more details.")));
            return;
        }
        Path pluginFile = BukkitJavaPluginReflection.getPluginFile(targetJavaPlugin).toPath();

        Bukkit.getGlobalRegionScheduler().run(this.plugin, task -> {
            if (unloadWithFeedback(sender, targetPlugin)) {
                loadPluginWithFeedback(sender, pluginFile);
            }
        });
    }

    private boolean unloadWithFeedback(CommandSender sender, Plugin targetPlugin) {
        try {
            this.plugin.unloadPlugin(targetPlugin);
        } catch (Exception ex) {
            sender.sendMessage(CorkStyling.PREFIX
                    .append(Component.text("failed to unload plugin: "))
                    .append(Component.text(String.valueOf(ex.getMessage()))));
            return false;
        }

        sender.sendMessage(CorkStyling.PREFIX
                .append(Component.text("disabled and unloaded plugin"))
                .appendSpace()
                .append(Component.text(targetPlugin.getName(), CorkStyling.PRIMARY_COLOR)));
        return true;
    }

    private void loadPluginWithFeedback(CommandSender sender, Path pluginFile) {
        Bukkit.getGlobalRegionScheduler().run(this.plugin, task -> {
            try {
                Plugin loadedPlugin = this.plugin.loadPlugin(pluginFile);
                sender.sendMessage(CorkStyling.PREFIX
                        .append(Component.text("loaded and enabled plugin"))
                        .appendSpace()
                        .append(Component.text(loadedPlugin.getName(), CorkStyling.PRIMARY_COLOR)));
            } catch (Exception ex) {
                sender.sendMessage(CorkStyling.PREFIX
                        .append(Component.text("failed to load plugin: "))
                        .append(Component.text(String.valueOf(ex.getMessage()))));
            }
        });
    }
}
