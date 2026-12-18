package settingdust.moreprofiling.mixin.worldloadprofiling;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @WrapMethod(method = "loadLevel")
    private void moreprofiling$startProfiling(final Operation<Void> original) {
        try (var session = MoreProfilingCallbacksKt.startWorldLoading()) {
            original.call();
        }
    }
}
