package settingdust.moreprofiling.mixin.worldgenevents.structure;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.moreprofiling.StructurePlaceEvent;
import settingdust.moreprofiling.TryPlaceStructureEvent;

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
        final List instance, final Consumer consumer, final Operation<Void> original, @Local Supplier<String> name
    ) {
        var event = new StructurePlaceEvent(name.get());
        event.begin();
        original.call(instance, consumer);
        event.commit();
    }

    @WrapMethod(method = "tryGenerateStructure")
    private boolean moreprofiling$trySetStructureStart$startEvent(
        final StructureSet.StructureSelectionEntry weightedEntry,
        final StructureManager structureAccessor,
        final RegistryAccess dynamicRegistryManager,
        final RandomState noiseConfig,
        final StructureTemplateManager structureManager,
        final long seed,
        final ChunkAccess chunk,
        final ChunkPos pos,
        final SectionPos sectionPos,
        final Operation<Boolean> original
    ) {
        var structure = weightedEntry.structure();
        var event = new TryPlaceStructureEvent(weightedEntry.structure()
                                                            .unwrapKey()
                                                            .map(it -> it.location().toString())
                                                            .orElseGet(() -> structure.value().getClass().getName()));
        event.begin();
        var result = original.call(
            weightedEntry,
            structureAccessor,
            dynamicRegistryManager,
            noiseConfig,
            structureManager,
            seed,
            chunk,
            pos,
            sectionPos
        );
        event.commit();
        return result;
    }
}

