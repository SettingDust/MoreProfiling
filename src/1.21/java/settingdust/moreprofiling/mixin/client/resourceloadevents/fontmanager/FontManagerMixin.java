package settingdust.moreprofiling.mixin.client.resourceloadevents.fontmanager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.moreprofiling.FontManagerLoadEvent;

import java.util.List;
import java.util.Set;

@Mixin(FontManager.class)
public class FontManagerMixin {
    @WrapMethod(method = "lambda$apply$16")
    private void moreprofiling$startEvent(
        final Set set,
        final ResourceLocation id,
        final List fonts,
        final Operation<Void> original
    ) {
        var event = new FontManagerLoadEvent(id.toString());
        event.begin();
        original.call(set, id, fonts);
        event.commit();
    }
}
