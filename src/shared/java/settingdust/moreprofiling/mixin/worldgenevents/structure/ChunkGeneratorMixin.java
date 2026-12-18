package settingdust.moreprofiling.mixin.worldgenevents.structure;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.moreprofiling.StructurePlaceEvent;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
    @WrapOperation(
        method = "applyBiomeDecoration",
        at = @At(value = "INVOKE", target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V")
    )
    private void moreprofiling$startEvent(
        final List<?> instance, final Consumer<?> consumer, final Operation<Void> original, @Local Supplier<String> name
    ) {
        var event = new StructurePlaceEvent(name.get());
        event.begin();
        original.call(instance, consumer);
        event.commit();
    }
}
