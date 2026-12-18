package settingdust.moreprofiling.mixin.worldgenevents.structure;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.moreprofiling.TryPlaceStructureEvent;

@Mixin(ChunkGenerator.class)
public class TryGenerateStructureMixin {
    @Inject(method = "tryGenerateStructure", at = @At("HEAD"))
    private void moreprofiling$startEvent(
        final CallbackInfoReturnable<Boolean> cir,
        @Local(argsOnly = true) StructureSet.StructureSelectionEntry entry,
        @Share("attempt") LocalRef<TryPlaceStructureEvent> attempt
    ) {
        var structure = entry.structure();
        var event = new TryPlaceStructureEvent(structure.unwrapKey()
            .map(key -> key.identifier().toString())
            .orElseGet(() -> structure.value().getClass().getName()));
        attempt.set(event);
        event.begin();
    }

    @Inject(method = "tryGenerateStructure", at = @At("RETURN"))
    private void moreprofiling$finishEvent(
        final CallbackInfoReturnable<Boolean> cir,
        @Share("attempt") LocalRef<TryPlaceStructureEvent> attempt
    ) {
        attempt.get().commit();
    }
}
