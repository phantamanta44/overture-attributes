package st.evening.mc.overture.attributes.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import st.evening.mc.overture.attributes.event.AddExhaustionEvent;
import st.evening.mc.overture.attributes.event.CheckFlySpeedEvent;

@Mixin(EntityPlayer.class)
abstract class EntityPlayerMixin {
    @WrapOperation(
            method = "addExhaustion(F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FoodStats;addExhaustion(F)V")
    )
    public void addExhaustion_addExhaustion(final FoodStats instance, final float exhaustion,
                                            final Operation<Void> original) {
        final AddExhaustionEvent event = new AddExhaustionEvent((EntityPlayer) (Object) this, exhaustion);
        if (MinecraftForge.EVENT_BUS.post(event)) return;
        final float modifiedExhaustion = event.getExhaustion();
        if (modifiedExhaustion <= 0) return;
        original.call(instance, modifiedExhaustion);
    }

    @ModifyExpressionValue(
            method = "travel(FFF)V",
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
