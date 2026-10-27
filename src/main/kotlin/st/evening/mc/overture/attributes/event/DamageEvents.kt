package st.evening.mc.overture.attributes.event

import net.minecraft.entity.EntityLivingBase
import net.minecraft.util.DamageSource
import net.minecraftforge.fml.common.eventhandler.Event

class ArmourCalculationsEvent(
    val entity: EntityLivingBase,
    val damage: Float,
    val damageSource: DamageSource,
    armour: Float,
    armourToughness: Float
) : Event() {
    var armour: Float = armour
        set(value) {
            field = value.coerceAtLeast(0F)
        }
    var armourToughness: Float = armourToughness
        set(value) {
            field = value.coerceAtLeast(0F)
        }
    var overrideResult: Float? = null
}
