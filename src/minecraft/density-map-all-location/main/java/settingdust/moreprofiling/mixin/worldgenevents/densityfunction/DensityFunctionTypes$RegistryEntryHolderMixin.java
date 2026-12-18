package settingdust.moreprofiling.mixin.worldgenevents.densityfunction;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.moreprofiling.NamedDensityFunctionApplyEvent;

@Mixin(DensityFunctions.HolderHolder.class)
public class DensityFunctionTypes$RegistryEntryHolderMixin {
    @Shadow
    @Final
    private Holder<DensityFunction> function;

    @WrapMethod(method = "mapAll")
    private DensityFunction moreprofiling$startEvent(
        final DensityFunction.Visitor visitor,
        final Operation<DensityFunction> original
    ) {
        if (function.unwrapKey().isEmpty()) return original.call(visitor);
        var event = new NamedDensityFunctionApplyEvent(function.unwrapKey().get().location().toString());
        event.begin();
        var result = original.call(visitor);
        event.commit();
        return result;
    }
}
