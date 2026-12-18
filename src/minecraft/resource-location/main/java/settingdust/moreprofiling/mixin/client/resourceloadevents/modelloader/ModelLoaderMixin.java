package settingdust.moreprofiling.mixin.client.resourceloadevents.modelloader;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.moreprofiling.ModelLoadEvent;

@Mixin(ModelBakery.class)
public class ModelLoaderMixin {
    @WrapMethod(method = "loadBlockModel")
    private BlockModel moreprofiling$recordEvent(
        final ResourceLocation id, final Operation<BlockModel> original
    ) {
        var event = new ModelLoadEvent(id.toString());
        event.begin();
        var result = original.call(id);
        event.commit();
        return result;
    }
}
