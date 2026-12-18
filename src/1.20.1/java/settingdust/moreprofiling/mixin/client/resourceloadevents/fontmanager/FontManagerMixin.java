package settingdust.moreprofiling.mixin.client.resourceloadevents.fontmanager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.moreprofiling.FontManagerLoadEvent;

import java.util.List;

@Mixin(FontManager.class)
public class FontManagerMixin {
    @WrapMethod(method = "lambda$apply$16")
    private void moreprofiling$startEvent(
        final ResourceLocation fontId,
        final List providers,
        final Operation<Void> original
    ) {
        var event = new FontManagerLoadEvent(fontId.toString());
        event.begin();
        original.call(fontId, providers);
        event.commit();
    }
}
