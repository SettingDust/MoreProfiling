package settingdust.moreprofiling.mixin.worldgenevents.structure;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.moreprofiling.TryPlaceStructureEvent;

@Mixin(StructureSet.class)
public class TryGenerateStructureMixin {
    @Inject(method = "tryGenerateStructure", at = @At("HEAD"))
    private static void moreprofiling$startEvent(
        final CallbackInfoReturnable<StructureStart> cir,
        @Local(argsOnly = true) Holder<Structure> structure,
        @Share("attempt") LocalRef<TryPlaceStructureEvent> attempt
    ) {
        var event = new TryPlaceStructureEvent(structure.unwrapKey()
            .map(key -> key.identifier().toString())
            .orElseGet(() -> structure.value().getClass().getName()));
        attempt.set(event);
        event.begin();
    }

    @Inject(method = "tryGenerateStructure", at = @At("RETURN"))
    private static void moreprofiling$finishEvent(
        final CallbackInfoReturnable<StructureStart> cir,
        @Share("attempt") LocalRef<TryPlaceStructureEvent> attempt
    ) {
        attempt.get().commit();
    }
}
