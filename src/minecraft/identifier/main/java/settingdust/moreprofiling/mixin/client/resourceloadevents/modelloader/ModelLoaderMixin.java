package settingdust.moreprofiling.mixin.client.resourceloadevents.modelloader;

import com.mojang.datafixers.util.Pair;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.moreprofiling.ModelLoadEvent;

import java.util.Map;

@Mixin(ModelManager.class)
public class ModelLoaderMixin {
    @Shadow @Final private static FileToIdConverter MODEL_LISTER;

    @WrapMethod(method = "lambda$loadBlockModels$2")
    private static Pair<?, ?> moreprofiling$recordEvent(
        final Map.Entry<Identifier, Resource> resource, final Operation<Pair<?, ?>> original
    ) {
        var id = MODEL_LISTER.fileToId(resource.getKey());
        var event = new ModelLoadEvent(id.toString());
        event.begin();
        var result = original.call(resource);
        event.commit();
        return result;
    }
}
