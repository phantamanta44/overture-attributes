package st.evening.mc.overture.attributes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import st.evening.mc.overture.attributes.event.AddExhaustionEvent;

@Mixin(FoodStats.class)
abstract class FoodStatsMixin {
    @WrapOperation(
            method = "onUpdate(Lnet/minecraft/entity/player/EntityPlayer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FoodStats;addExhaustion(F)V"),
            // there's a risk that some other mod may redirect this to player#addExhaustion, so we want to make sure
            // that if that happens, we see this method *afterwards*, in which case this wrap will fail
            order = 1200
    )
    public void onUpdate_addExhaustion(final FoodStats instance, final float exhaustion,
                                       final Operation<Void> original, final EntityPlayer player) {
        final AddExhaustionEvent event = new AddExhaustionEvent(player, exhaustion);
        if (MinecraftForge.EVENT_BUS.post(event)) return;
        final float modifiedExhaustion = event.getExhaustion();
        if (modifiedExhaustion <= 0) return;
        original.call(instance, modifiedExhaustion);
    }
}
