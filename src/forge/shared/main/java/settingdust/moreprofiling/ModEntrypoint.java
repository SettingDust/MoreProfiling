package settingdust.moreprofiling;

import net.minecraftforge.fml.common.Mod;

@Mod("more_profiling")
public final class ModEntrypoint {
    public ModEntrypoint() {
        EntrypointKt.startLaunchProfiling();
    }
}
