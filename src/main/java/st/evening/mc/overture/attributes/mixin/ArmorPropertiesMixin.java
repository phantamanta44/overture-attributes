package st.evening.mc.overture.attributes.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.NonNullList;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import st.evening.mc.overture.attributes.event.ArmourCalculationsEvent;

@Mixin(value = ISpecialArmor.ArmorProperties.class, remap = false)
abstract class ArmorPropertiesMixin {
    @WrapOperation(
            method = "applyArmor(Lnet/minecraft/entity/EntityLivingBase;" +
                    "Lnet/minecraft/util/NonNullList;Lnet/minecraft/util/DamageSource;D)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/util/CombatRules;getDamageAfterAbsorb(FFF)F")
    )
    private static float applyArmor_getDamageAfterAbsorb(final float damage,
                                                         final float totalArmor,
                                                         final float toughnessAttribute,
                                                         final Operation<Float> original,
                                                         final EntityLivingBase entity,
                                                         final NonNullList<ItemStack> inventory,
                                                         final DamageSource source) {
        final ArmourCalculationsEvent event = new ArmourCalculationsEvent(
                entity, damage, source, totalArmor, toughnessAttribute);
        MinecraftForge.EVENT_BUS.post(event);
        return original.call(damage, event.getArmour(), event.getArmourToughness());
    }
}
