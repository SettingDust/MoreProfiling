package settingdust.moreprofiling.mixin.enabledebugreloader;

import net.minecraft.server.packs.resources.SimpleReloadInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SimpleReloadInstance.class)
public class SimpleResourceReloadMixin {
    @ModifyVariable(method = "create", at = @At("HEAD"), argsOnly = true)
    private static boolean moreprofiling$profiled(boolean profiled) {
        return true;
    }
}
