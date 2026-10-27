package st.evening.mc.overture.attributes.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import st.evening.mc.overture.attributes.event.CheckFlySpeedEvent;

@Mixin(EntityPlayerSP.class)
abstract class EntityPlayerSPMixin {
    @ModifyExpressionValue(
            method = "onLivingUpdate()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerCapabilities;getFlySpeed()F"
            )
    )
    public float onLivingUpdate_getFlySpeed(final float original) {
        final CheckFlySpeedEvent event = new CheckFlySpeedEvent((EntityPlayer) (Object) this, original);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getFlySpeed();
    }
}
