package settingdust.moreprofiling;

import net.neoforged.fml.common.Mod;

@Mod("more_profiling")
public final class ModEntrypoint {
    public ModEntrypoint() {
        EntrypointKt.startLaunchProfiling();
    }
}
