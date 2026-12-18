package settingdust.moreprofiling.mixin.resourceloadevents.findresources;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import settingdust.moreprofiling.FindAllResourcesEvent;
import settingdust.moreprofiling.FindResourcesEvent;

@Mixin(FallbackResourceManager.class)
public class NamespaceResourceManagerMixin {

    @WrapOperation(
        method = "listResources",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/packs/PackResources;listResources(Lnet/minecraft/server/packs/PackType;Ljava/lang/String;Ljava/lang/String;Lnet/minecraft/server/packs/PackResources$ResourceOutput;)V"
        )
    )
    private void moreprofiling$findResources$recordEvent(
        final PackResources instance,
        final PackType type,
        final String namespace,
        final String startingPath,
        final PackResources.ResourceOutput resultConsumer,
        final Operation<Void> original
    ) {
        var event = new FindResourcesEvent(type.name(), instance.packId(), namespace, startingPath);
        event.begin();
        original.call(instance, type, namespace, startingPath, resultConsumer);
        event.commit();
    }

    @WrapOperation(
        method = "listPackResources",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/packs/PackResources;listResources(Lnet/minecraft/server/packs/PackType;" +
                     "Ljava/lang/String;Ljava/lang/String;Lnet/minecraft/server/packs/PackResources$ResourceOutput;)V"
        )
    )
    private void moreprofiling$findAllResources$recordEvent(
        final PackResources instance,
        final PackType type,
        final String namespace,
        final String startingPath,
        final PackResources.ResourceOutput resultConsumer,
        final Operation<Void> original
    ) {
        var event = new FindAllResourcesEvent(type.name(), instance.packId(), namespace, startingPath);
        event.begin();
        original.call(instance, type, namespace, startingPath, resultConsumer);
        event.commit();
    }
}
