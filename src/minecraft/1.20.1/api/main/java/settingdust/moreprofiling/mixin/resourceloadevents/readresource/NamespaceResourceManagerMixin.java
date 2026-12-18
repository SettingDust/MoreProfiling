package settingdust.moreprofiling.mixin.resourceloadevents.readresource;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.IoSupplier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.moreprofiling.ResourceManagerReadResourceEvent;

import java.io.InputStream;

@Mixin(FallbackResourceManager.class)
public class NamespaceResourceManagerMixin {
    @ModifyReturnValue(method = "wrapForDebug", at = @At("RETURN"))
    private static IoSupplier<InputStream> moreprofiling$wrapStreamForProfiling(
        final IoSupplier<InputStream> original,
        ResourceLocation id,
        PackResources pack
    ) {
        return ResourceManagerReadResourceEvent.ProfilingStream.Companion.wrap(original, id.toString(), pack.packId());
    }
}
