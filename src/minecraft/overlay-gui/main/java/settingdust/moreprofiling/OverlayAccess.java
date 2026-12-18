package settingdust.moreprofiling;

import net.minecraft.client.Minecraft;

public final class OverlayAccess {
    private OverlayAccess() {}

    public static boolean isClear(Minecraft client) {
        return client.gui.overlay() == null;
    }
}
