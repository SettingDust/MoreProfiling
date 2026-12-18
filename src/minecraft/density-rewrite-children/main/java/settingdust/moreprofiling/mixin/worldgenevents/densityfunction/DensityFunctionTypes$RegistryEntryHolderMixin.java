package settingdust.moreprofiling.mixin.worldgenevents.densityfunction;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.moreprofiling.NamedDensityFunctionApplyEvent;

@Mixin(DensityFunctions.HolderHolder.class)
public class DensityFunctionTypes$RegistryEntryHolderMixin {
    @Shadow
    @Final
    private Holder<DensityFunction> function;

    @WrapMethod(method = "rewriteChildren")
    private DensityFunction moreprofiling$startEvent(
        final DfRewriteRule rule,
        final Operation<DensityFunction> original
    ) {
        var key = function.unwrapKey();
        if (key.isEmpty()) return original.call(rule);

        var event = new NamedDensityFunctionApplyEvent(key.get().identifier().toString());
        event.begin();
        var result = original.call(rule);
        event.commit();
        return result;
    }
}
