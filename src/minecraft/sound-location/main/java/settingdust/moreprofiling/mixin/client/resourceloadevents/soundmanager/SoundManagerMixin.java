package settingdust.moreprofiling.mixin.client.resourceloadevents.soundmanager;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import settingdust.moreprofiling.SoundManagerRegisterEvent;

@Mixin(SoundManager.class)
public class SoundManagerMixin {
    @WrapOperation(
        method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/client/sounds/SoundManager$Preparations;",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/sounds/SoundManager$Preparations;handleRegistration(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/client/resources/sounds/SoundEventRegistration;)V"
        )
    )
    private void moreprofiling$recordEvent(
        @Coerce final Object instance,
        final ResourceLocation id,
        final SoundEventRegistration entry,
        final Operation<Void> original,
        @Local String prefix
    ) {
        var event = new SoundManagerRegisterEvent(prefix + ":" + id);
        event.begin();
        original.call(instance, id, entry);
        event.commit();
    }
}
