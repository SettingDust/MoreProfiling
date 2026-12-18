package settingdust.moreprofiling.mixin.client.resourceloadevents.texturemanager;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import settingdust.moreprofiling.TextureManagerLoadTextureEvent;

@Mixin(TextureManager.class)
public class TextureManagerMixin {
    @WrapMethod(method = "registerAndLoad")
    private void moreprofiling$recordEvent(
        final Identifier id, final ReloadableTexture texture, final Operation<Void> original
    ) {
        var event = new TextureManagerLoadTextureEvent(id.toString());
        event.begin();
        original.call(id, texture);
        event.commit();
    }
}
