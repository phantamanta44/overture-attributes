package st.evening.mc.overture.attributes.handler

import net.minecraft.entity.EntityLivingBase
import net.minecraftforge.fml.common.gameevent.TickEvent
import st.evening.mc.overture.attributes.OvertureAttributes
import st.evening.mc.prelude.api.registration.ModRegistrar
import st.evening.mc.prelude.api.registration.on

object TickHandler {
    internal fun init(reg: ModRegistrar) {
        reg.on(listener = ::onWorldTick)
    }

    private fun onWorldTick(event: TickEvent.WorldTickEvent) { // handles health regen
        if (event.phase != TickEvent.Phase.END || event.world.totalWorldTime % 20L != 0L) return
        event.world.loadedEntityList.forEach { entity ->
            if (entity is EntityLivingBase) {
                val regen = entity.getEntityAttribute(OvertureAttributes.defns.healthRegen).attributeValue.toFloat()
                if (regen >= 0F) {
                    entity.heal(regen)
                }
            }
        }
    }
}
