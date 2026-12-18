package settingdust.moreprofiling.mixin.client.resourceloadevents.citresewn;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

// Read the optional CIT Resewn fields without linking its API.
@Pseudo
@Mixin(targets = "shcm.shsupercm.fabric.citresewn.pack.format.PropertyGroup", remap = false)
public interface PropertyGroupAccessor {
    @Accessor(value = "identifier", remap = false)
    ResourceLocation moreprofiling$getIdentifier();

    @Accessor(value = "packName", remap = false)
    String moreprofiling$getPackName();
}
