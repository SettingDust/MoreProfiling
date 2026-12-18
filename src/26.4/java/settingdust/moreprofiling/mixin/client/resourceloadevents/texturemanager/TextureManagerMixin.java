package settingdust.moreprofiling.mixin.client.resourceloadevents.texturemanager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import settingdust.moreprofiling.TextureManagerLoadTextureEvent;

// TextureManager.Entry is private and loads the texture only on a cache miss.
@Mixin(targets = "net.minecraft.client.renderer.texture.TextureManager$Entry")
public class TextureManagerMixin {
    @Shadow @Final private Identifier identifier;

    @WrapMethod(method = "loadCurrentTexture")
    private void moreprofiling$recordEvent(
        final ResourceManager resources, final Operation<Void> original
    ) {
        var event = new TextureManagerLoadTextureEvent(identifier.toString());
        event.begin();
        original.call(resources);
        event.commit();
    }
}
