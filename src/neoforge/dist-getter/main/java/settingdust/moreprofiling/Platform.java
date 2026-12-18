package settingdust.moreprofiling;

import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.FMLEnvironment;

import java.nio.file.Path;

public final class Platform {
    private Platform() {}

    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static boolean isClient() {
        return FMLEnvironment.getDist().isClient();
    }

    public static boolean hasCitResewn() {
        return false;
    }
}
