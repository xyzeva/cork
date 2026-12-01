package ac.eva.cork.reflection;

import java.lang.reflect.Field;

import io.papermc.paper.plugin.manager.PaperPluginManagerImpl;

public final class PaperPluginManagerReflection {
    private PaperPluginManagerReflection() {}

    public static Object getPaperInstanceManager() {
        try {
            Field instanceManagerField = PaperPluginManagerImpl.class.getDeclaredField("instanceManager");
            instanceManagerField.setAccessible(true);

            return instanceManagerField.get(PaperPluginManagerImpl.getInstance());
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
