package settingdust.moreprofiling.mixin.client.resourceloadevents.languagemanager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.server.packs.PackResources;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.moreprofiling.LanguageManagerLoadLanguagesEvent;

import java.util.Map;

@Mixin(LanguageManager.class)
public class LanguageManagerMixin {
    @WrapMethod(method = "lambda$extractLanguages$0")
    private static void moreprofiling$recordEvent(
        final Map map,
        final PackResources pack,
        final Operation<Void> original
    ) {
        var event = new LanguageManagerLoadLanguagesEvent(pack.packId());
        event.begin();
        original.call(map, pack);
        event.commit();
    }
}
