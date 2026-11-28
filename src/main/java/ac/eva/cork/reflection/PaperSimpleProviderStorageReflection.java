package ac.eva.cork.reflection;

import java.lang.reflect.Field;
import java.util.List;

import io.papermc.paper.plugin.provider.PluginProvider;
import io.papermc.paper.plugin.storage.SimpleProviderStorage;

public final class PaperSimpleProviderStorageReflection {
    private PaperSimpleProviderStorageReflection() {}

    @SuppressWarnings("unchecked")
    public static List<PluginProvider<?>> getStorageProviders(SimpleProviderStorage<?> storage) {
        try {
            Field providersField = SimpleProviderStorage.class.getDeclaredField("providers");
            providersField.setAccessible(true);

            return (List<PluginProvider<?>>) providersField.get(storage);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
