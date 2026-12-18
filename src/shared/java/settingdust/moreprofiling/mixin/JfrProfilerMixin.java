package settingdust.moreprofiling.mixin;

import jdk.jfr.Event;
import net.minecraft.util.profiling.jfr.JfrProfiler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import settingdust.moreprofiling.MoreProfilingCallbacksKt;
import settingdust.moreprofiling.ProfilingSession;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Mixin(value = JfrProfiler.class, priority = 1001)
public class JfrProfilerMixin {
    @Mutable
    @Shadow
    @Final
    private static List<Class<? extends Event>> CUSTOM_EVENTS;

    @ModifyArg(
            method = "start(Ljava/io/Reader;Lnet/minecraft/util/profiling/jfr/Environment;)Z",
            at = @At(value = "INVOKE", target = "Ljdk/jfr/Recording;setDestination(Ljava/nio/file/Path;)V", remap = false))
    private Path moreprofiling$recordingDestination(final Path destination) {
        return ProfilingSession.recordingDestination(destination);
    }

    @Inject(
            method = "<clinit>",
            at =
                    @At(
                            value = "FIELD",
                            shift = At.Shift.AFTER,
                            target = "Lnet/minecraft/util/profiling/jfr/JfrProfiler;CUSTOM_EVENTS:Ljava/util/List;"))
    private static void moreprofiling$registerEvents(final CallbackInfo ci) {
        CUSTOM_EVENTS = new ArrayList<>(CUSTOM_EVENTS);
        MoreProfilingCallbacksKt.registerEvents(CUSTOM_EVENTS);
    }

    @Inject(method = "<clinit>", at = @At(value = "NEW", target = "net/minecraft/util/profiling/jfr/JfrProfiler"))
    private static void moreprofiling$freezeEvents(final CallbackInfo ci) {
        CUSTOM_EVENTS = List.copyOf(CUSTOM_EVENTS);
    }
}
