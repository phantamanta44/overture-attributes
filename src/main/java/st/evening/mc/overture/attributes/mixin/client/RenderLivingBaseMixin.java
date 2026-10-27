package st.evening.mc.overture.attributes.mixin.client;

import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import st.evening.mc.overture.attributes.OvertureAttributes;

@Mixin(RenderLivingBase.class)
abstract class RenderLivingBaseMixin<T extends EntityLivingBase> {
    @ModifyVariable(
            method = "setBrightness(Lnet/minecraft/entity/EntityLivingBase;FZ)Z",
            name = "flag1", // bit brittle innit
            at = @At("STORE")
    )
    protected boolean setBrightness_flag1(final boolean flag1, final T entitylivingbaseIn) {
        if (entitylivingbaseIn.deathTime > 0) return true;
        return OvertureAttributes.INSTANCE.getConfig().getMechanics().getRenderIFramesRed()
                ? entitylivingbaseIn.hurtResistantTime > entitylivingbaseIn.maxHurtResistantTime / 2F : flag1;
    }
}
