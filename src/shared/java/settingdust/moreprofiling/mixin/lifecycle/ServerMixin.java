package settingdust.moreprofiling.mixin.lifecycle;

import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.moreprofiling.EntrypointKt;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;

@Mixin(DedicatedServer.class)
abstract class ServerMixin {
    @Inject(method = "initServer", at = @At("RETURN"))
    private void moreprofiling$finishLaunch(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()) MoreProfilingCallbacksKt.finishLaunchProfiling();
    }

    @Inject(method = "onServerExit", at = @At("HEAD"))
    private void moreprofiling$stop(CallbackInfo ci) {
        EntrypointKt.stopProfiling();
    }
}
