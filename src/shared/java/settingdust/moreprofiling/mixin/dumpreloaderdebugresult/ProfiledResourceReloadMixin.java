package settingdust.moreprofiling.mixin.dumpreloaderdebugresult;

import java.util.List;
import net.minecraft.server.packs.resources.ProfiledReloadInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;

@Mixin(ProfiledReloadInstance.class)
public class ProfiledResourceReloadMixin {
    @Inject(method = "finish", at = @At(value = "HEAD"))
    private void moreprofiling$dumpResult(
            final List<ProfiledReloadInstance.State> summaries,
            final CallbackInfoReturnable<List<ProfiledReloadInstance.State>> cir) {
        MoreProfilingCallbacksKt.dumpResourceProfiling(summaries);
    }
}
