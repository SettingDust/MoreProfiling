package settingdust.moreprofiling.mixin.client.resourceloadevents.fontmanager;

import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import settingdust.moreprofiling.FontManagerLoadEvent;

import java.util.function.BiConsumer;

@Mixin(FontManager.class)
public class FontManagerMixin {
    @ModifyArg(
        method = "apply",
        at = @At(value = "INVOKE", target = "Ljava/util/Map;forEach(Ljava/util/function/BiConsumer;)V", remap = false),
        index = 0, require = 1, allow = 1
    )
    private BiConsumer<Object, Object> moreprofiling$profileFonts(final BiConsumer<Object, Object> load) {
        return (id, providers) -> {
            var event = new FontManagerLoadEvent(id.toString());
            event.begin();
            load.accept(id, providers);
            event.commit();
        };
    }
}
