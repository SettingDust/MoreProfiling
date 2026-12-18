package settingdust.moreprofiling.mixin.client.resourceloadevents.citresewn;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;
import settingdust.moreprofiling.CitLoadEvent;

// CIT Resewn is optional and absent from the compile classpath.
@Pseudo
@Mixin(targets = "shcm.shsupercm.fabric.citresewn.pack.PackParser", remap = false)
public class PackParserMixin {

    @Coerce
    @WrapMethod(method = "parseCIT", remap = false, require = 0)
    private static Object moreprofiling$recordEvent(
        @Coerce final Object properties,
        final ResourceManager resourceManager,
        final Operation<Object> original
    ) {
        var group = (PropertyGroupAccessor) properties;
        var event = new CitLoadEvent(group.moreprofiling$getIdentifier().toString(), group.moreprofiling$getPackName());
        event.begin();
        var result = original.call(properties, resourceManager);
        event.commit();
        return result;
    }
}
