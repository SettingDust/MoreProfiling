package settingdust.moreprofiling.mixin.resourceloadprofiling;

import net.minecraft.server.packs.resources.SimpleReloadInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;
import settingdust.moreprofiling.ProfilingSession;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Mixin(SimpleReloadInstance.class)
public class SimpleResourceReloadMixin {
    @Shadow protected CompletableFuture<List<?>> allDone;
    @Unique private ProfilingSession moreprofiling$session;

    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"))
    private void moreprofiling$startProfiling(final CallbackInfo ci) {
        moreprofiling$session = MoreProfilingCallbacksKt.startResourceLoading();
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void moreprofiling$stopProfiling(final CallbackInfo ci) {
        final var session = moreprofiling$session;
        if (session != null) {
            moreprofiling$session = null;
            allDone.whenComplete((result, error) -> session.close());
        }
    }
}
