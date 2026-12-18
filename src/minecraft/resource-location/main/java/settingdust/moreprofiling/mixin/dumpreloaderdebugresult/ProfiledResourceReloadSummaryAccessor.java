package settingdust.moreprofiling.mixin.dumpreloaderdebugresult;

import net.minecraft.server.packs.resources.ProfiledReloadInstance;
import net.minecraft.util.profiling.ProfileResults;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ProfiledReloadInstance.State.class)
public interface ProfiledResourceReloadSummaryAccessor {
    @Accessor
    String getName();

    @Accessor("preparationResult")
    ProfileResults getPrepareProfile();

    @Accessor("reloadResult")
    ProfileResults getApplyProfile();
}
