package st.evening.mc.overture.attributes.handler

import net.minecraft.util.math.MathHelper
import net.minecraftforge.event.entity.living.PotionEvent
import net.minecraftforge.event.entity.player.PlayerEvent
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent
import net.minecraftforge.fml.common.eventhandler.EventPriority
import st.evening.mc.overture.attributes.OvertureAttributes
import st.evening.mc.overture.attributes.attribute.getAttributePercentageValue
import st.evening.mc.overture.attributes.event.AddExhaustionEvent
import st.evening.mc.overture.attributes.event.CheckFlySpeedEvent
import st.evening.mc.overture.attributes.event.PlayerCapabilitiesConstructionEvent
import st.evening.mc.overture.attributes.mixin.PlayerCapabilitiesAccessor
import st.evening.mc.overture.attributes.mixin.PotionAccessor
import st.evening.mc.overture.attributes.util.PersistHelper
import st.evening.mc.prelude.api.registration.ModRegistrar
import st.evening.mc.prelude.api.registration.on

object EntityHandler {
    fun init(reg: ModRegistrar) {
        reg.on<PlayerEvent.Clone> { event ->
            PersistHelper.copyPersistentModifiers(event.original, event.entityPlayer)
        }
        reg.on(priority = EventPriority.HIGH, listener = ::onPotionEffectAppliedEarly)
        reg.on(listener = ::onAddExhaustion)
        reg.on(priority = EventPriority.LOWEST, listener = ::onPickupXpLatest)
        reg.on(listener = ::onPlayerCapabilitiesConstructed)
        reg.on(listener = ::onCheckFlySpeed)
    }

    private fun onPotionEffectAppliedEarly(event: PotionEvent.PotionAddedEvent) { // handles status effect duration
        if (event.entityLiving.world.isRemote) return
        val effect = event.potionEffect
        if ((effect.potion as PotionAccessor).`overtureattributes$beneficial`()) {
            if (OvertureAttributes.config.attributes.buffDurationCurableOnly && effect.curativeItems.isEmpty()) return
            val mod = event.entityLiving.getAttributePercentageValue(OvertureAttributes.defns.buffDuration)
            if (mod != 1.0) {
                effect.duration = MathHelper.ceil(effect.duration * mod)
            }
        } else if (effect.potion.isBadEffect) {
            if (OvertureAttributes.config.attributes.debuffDurationCurableOnly && effect.curativeItems.isEmpty()) return
            val mod = event.entityLiving.getAttributePercentageValue(OvertureAttributes.defns.debuffDuration)
            if (mod != 1.0) {
                effect.duration = MathHelper.ceil(effect.duration * mod)
            }
        }
    }

    private fun onAddExhaustion(event: AddExhaustionEvent) { // handles exhaustion modifiers
        event.exhaustion = (event.exhaustion *
            event.player.getAttributePercentageValue(OvertureAttributes.defns.exhaustion).toFloat())
            .coerceAtLeast(0F)
    }

    // must run as late as possible to make sure the event isn't cancelled after we've modified the XP orb's value
    private fun onPickupXpLatest(event: PlayerPickupXpEvent) { // handles xp gained
        val mod = event.entityPlayer.getAttributePercentageValue(OvertureAttributes.defns.xpGained)
        if (mod <= 0.0) {
            event.isCanceled = true
            return
        }
        event.orb.xpValue = MathHelper.ceil(event.orb.xpValue * mod)
    }

    private fun onPlayerCapabilitiesConstructed(event: PlayerCapabilitiesConstructionEvent) {
        val configFlySpeed = OvertureAttributes.config.mechanics.baseCreativeFlightSpeed
        if (configFlySpeed < 0F) return
        (event.capabilities as PlayerCapabilitiesAccessor).`overtureattributes$flySpeed`(configFlySpeed)
    }

    private fun onCheckFlySpeed(event: CheckFlySpeedEvent) { // handles flight speed
        event.flySpeed *= event.player.getAttributePercentageValue(OvertureAttributes.defns.flightSpeed).toFloat()
    }
}
