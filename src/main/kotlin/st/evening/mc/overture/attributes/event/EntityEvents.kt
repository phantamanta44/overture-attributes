package st.evening.mc.overture.attributes.event

import net.minecraft.entity.player.EntityPlayer
import net.minecraft.entity.player.PlayerCapabilities
import net.minecraftforge.fml.common.eventhandler.Cancelable
import net.minecraftforge.fml.common.eventhandler.Event

class PlayerCapabilitiesConstructionEvent(val capabilities: PlayerCapabilities) : Event()

class CheckFlySpeedEvent(val player: EntityPlayer, var flySpeed: Float) : Event()

@Cancelable
class AddExhaustionEvent(val player: EntityPlayer, exhaustion: Float) : Event() {
    var exhaustion: Float = exhaustion
        set(value) {
            field = value.coerceAtLeast(0F)
        }
}
