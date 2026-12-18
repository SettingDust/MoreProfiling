package settingdust.moreprofiling.mixin.redirectprofilertojfr;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.util.profiling.ActiveProfiler;
import net.minecraft.util.profiling.ProfileResults;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.moreprofiling.ProfilerEvent;

@Mixin(ActiveProfiler.class)
public class ProfilerSystemMixin {
    @Shadow
    private String path;

    @Unique
    private final Map<String, ProfilerEvent> moreprofiling$currentEvents = Maps.newHashMap();

    @Inject(
            method = "push(Ljava/lang/String;)V",
            at = @At(value = "INVOKE", remap = false, target = "Lit/unimi/dsi/fastutil/longs/LongList;add(J)Z"))
    private void moreprofiling$startJFR(final String location, final CallbackInfo ci) {
        var profilerEvent = new ProfilerEvent(path.replace(ProfileResults.PATH_SEPARATOR, '/'));
        moreprofiling$currentEvents.put(path, profilerEvent);
        profilerEvent.begin();
    }

    @Inject(
            method = "pop",
            at =
                    @At(
                            value = "FIELD",
                            opcode = Opcodes.PUTFIELD,
                            target = "Lnet/minecraft/util/profiling/ActiveProfiler;path:Ljava/lang/String;"))
    private void moreprofiling$stopJFR(final CallbackInfo ci) {
        var profilerEvent = moreprofiling$currentEvents.get(path);
        profilerEvent.commit();
        moreprofiling$currentEvents.remove(path);
    }
}
