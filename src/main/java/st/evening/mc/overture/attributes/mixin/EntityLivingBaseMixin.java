package st.evening.mc.overture.attributes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import st.evening.mc.overture.attributes.event.ArmourCalculationsEvent;

@Mixin(EntityLivingBase.class)
abstract class EntityLivingBaseMixin {
    @WrapOperation(
            method = "applyArmorCalculations(Lnet/minecraft/util/DamageSource;F)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/CombatRules;getDamageAfterAbsorb(FFF)F")
    )
    public float applyArmorCalculations_getDamageAfterAbsorb(final float damage,
                                                             final float totalArmor,
                                                             final float toughnessAttribute,
                                                             final Operation<Float> original,
                                                             final DamageSource source) {
        final ArmourCalculationsEvent event = new ArmourCalculationsEvent(
                (EntityLivingBase) (Object) this, damage, source, totalArmor, toughnessAttribute);
        MinecraftForge.EVENT_BUS.post(event);
        return original.call(damage, event.getArmour(), event.getArmourToughness());
    }
}
