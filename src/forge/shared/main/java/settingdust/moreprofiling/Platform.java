package settingdust.moreprofiling;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.FMLEnvironment;

import java.nio.file.Path;

public final class Platform {
    private Platform() {}

    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static boolean isClient() {
        return FMLEnvironment.dist.isClient();
    }

    public static boolean hasCitResewn() {
        return false;
    }
}
