package st.evening.mc.overture.attributes.mixin;

import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import st.evening.mc.overture.attributes.event.PlayerCapabilitiesConstructionEvent;

@Mixin(PlayerCapabilities.class)
abstract class PlayerCapabilitiesMixin {
    @Inject(method = "<init>()V", at = @At("TAIL"))
    public void ctor(final CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new PlayerCapabilitiesConstructionEvent((PlayerCapabilities) (Object) this));
    }
}
