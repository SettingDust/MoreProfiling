package settingdust.moreprofiling.mixin.client.lifecycle;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.moreprofiling.EntrypointKt;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;

@Mixin(Minecraft.class)
abstract class ClientMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void moreprofiling$finishLaunch(CallbackInfo ci) {
        if (MoreProfilingCallbacksKt.getLaunchProfiling() && ((Minecraft) (Object) this).gui.overlay() == null) {
            MoreProfilingCallbacksKt.finishLaunchProfiling();
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void moreprofiling$stop(CallbackInfo ci) {
        EntrypointKt.stopProfiling();
    }
}
