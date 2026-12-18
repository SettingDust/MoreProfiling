package settingdust.moreprofiling.mixin.worldgenevents.structure;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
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
import settingdust.moreprofiling.TryPlaceStructureEvent;

@Mixin(ChunkGenerator.class)
public class TryGenerateStructureMixin {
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

