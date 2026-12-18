package settingdust.moreprofiling;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public final class FabricEntrypoint implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        EntrypointKt.startLaunchProfiling();
    }
}
