package settingdust.moreprofiling.mixin.resourceloadprofiling;

import java.util.concurrent.CompletableFuture;
import net.minecraft.server.packs.resources.SimpleReloadInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;
import settingdust.moreprofiling.ProfilingSession;

@Mixin(SimpleReloadInstance.class)
public abstract class SimpleResourceReloadMixin {
    @Shadow public abstract CompletableFuture<?> done();
    @Unique private ProfilingSession moreprofiling$session;

    @Inject(method = "startTasks", at = @At("HEAD"))
    private void moreprofiling$startProfiling(final CallbackInfo ci) {
        moreprofiling$session = MoreProfilingCallbacksKt.startResourceLoading();
    }

    @Inject(method = "startTasks", at = @At("TAIL"))
    private void moreprofiling$stopProfiling(final CallbackInfo ci) {
        final var session = moreprofiling$session;
        if (session != null) {
            moreprofiling$session = null;
            done().whenComplete((result, error) -> session.close());
        }
    }
}
