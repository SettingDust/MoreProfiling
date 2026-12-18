package settingdust.moreprofiling.mixin.suppressprofilerinfologging;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import java.util.function.Supplier;
import net.minecraft.util.profiling.jfr.SummaryReporter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SummaryReporter.class)
public class JfrListenerMixin {
    @WrapWithCondition(
            method = "recordingStopped",
            at =
                    @At(
                            value = "INVOKE",
                            ordinal = 1,
                            target =
                                    "Lnet/minecraft/util/profiling/jfr/SummaryReporter;infoWithFallback(Ljava/util/function/Supplier;)V"))
    private boolean moreprofiling$avoidSpamInfo(final Supplier<String> logSupplier) {
        return false;
    }
}
