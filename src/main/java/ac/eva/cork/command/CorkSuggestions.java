package ac.eva.cork.command;

import java.util.Arrays;
import java.util.List;

import io.papermc.paper.command.brigadier.bukkit.BukkitBrigForwardingMap;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.incendo.cloud.annotations.suggestion.Suggestions;

import ac.eva.cork.paper.PluginFileIndex;

public final class CorkSuggestions {
    private final PluginFileIndex pluginFileIndex;

    public CorkSuggestions(PluginFileIndex pluginFileIndex) {
        this.pluginFileIndex = pluginFileIndex;
    }

    @Suggestions("pluginFiles")
    public List<String> pluginFileSuggestions() {
        return this.pluginFileIndex.pluginNames();
    }

    @Suggestions("plugins")
    public List<String> pluginsSuggestions() {
        return Arrays.stream(Bukkit.getPluginManager().getPlugins())
                .map(Plugin::getName)
                .toList();
    }

    @Suggestions("commands")
    public List<String> commandSuggestions() {
        return List.copyOf(BukkitBrigForwardingMap.INSTANCE.keySet());
    }
}
