package st.evening.mc.overture.attributes.handler

import net.minecraft.entity.EntityLivingBase
import net.minecraft.init.SoundEvents
import net.minecraft.network.play.server.SPacketAnimation
import net.minecraft.world.WorldServer
import net.minecraftforge.event.entity.living.LivingAttackEvent
import net.minecraftforge.event.entity.living.LivingHealEvent
import net.minecraftforge.event.entity.living.LivingHurtEvent
import net.minecraftforge.event.entity.player.CriticalHitEvent
import net.minecraftforge.fml.common.eventhandler.Event
import net.minecraftforge.fml.common.eventhandler.EventPriority
import st.evening.mc.overture.attributes.OvertureAttributes
import st.evening.mc.overture.attributes.attribute.getAttributePercentageValue
import st.evening.mc.overture.attributes.event.ArmourCalculationsEvent
import st.evening.mc.overture.attributes.util.bernoulliAttribute
import st.evening.mc.overture.attributes.util.isUnmodifiableDamage
import st.evening.mc.prelude.api.registration.ModRegistrar
import st.evening.mc.prelude.api.registration.on
import st.evening.mc.prelude.api.util.math.FloatArithmetic
import kotlin.math.roundToInt

class DamageHandler(reg: ModRegistrar) {
    private var cachedIsCritical: Boolean = false
    private var cachedPreModDamage: Float = 0F

    init {
        reg.on(priority = EventPriority.HIGH, listener = ::onCriticalHitCheckEarly)
        reg.on(priority = EventPriority.HIGH, listener = ::onLivingAttackEarly)
        reg.on(priority = EventPriority.LOW, listener = ::onLivingAttackLate)
        reg.on(listener = ::onArmourCalculations)
        reg.on(priority = EventPriority.HIGHEST, listener = ::onLivingHurtEarliest)
        reg.on(priority = EventPriority.HIGH, listener = ::onLivingHurtEarly)
        reg.on(priority = EventPriority.LOWEST, listener = ::onLivingHurtLatest)
        reg.on(priority = EventPriority.HIGH, listener = ::onLivingHealEarly)
    }

    private fun onCriticalHitCheckEarly(event: CriticalHitEvent) { // handles crit chance and damage
        val player = event.entityPlayer
        if (event.isVanillaCritical) {
            if (
                OvertureAttributes.config.mechanics.disableVanillaCrits &&
                (player.world.isRemote || !player.bernoulliAttribute(OvertureAttributes.defns.critChance))
            ) {
                event.result = Event.Result.DENY
                return
            }
        } else if (!player.world.isRemote && player.bernoulliAttribute(OvertureAttributes.defns.critChance)) {
            event.result = Event.Result.ALLOW
        } else {
            return
        }
        event.damageModifier = event.damageModifier - event.oldDamageModifier + 1F +
            player.getAttributePercentageValue(OvertureAttributes.defns.critDamage).toFloat()
    }

    private fun onLivingAttackEarly(event: LivingAttackEvent) { // handles evasion and accuracy
        val victim = event.entityLiving
        if (victim.world.isRemote) return // this is random so we only check it on the server
        val source = event.source
        val amount = event.amount
        if (
            !OvertureAttributes.config.attributes.evasionChanceDodgesUnmodifiable &&
            source.isUnmodifiableDamage(amount)
        ) return
        val attacker = source.trueSource
        if (
            if (attacker == null) {
                !OvertureAttributes.config.attributes.evasionChanceDodgesNonEntity ||
                    !victim.bernoulliAttribute(OvertureAttributes.defns.evasionChance)
            } else {
                !victim.bernoulliAttribute(OvertureAttributes.defns.evasionChance) ||
                    (attacker is EntityLivingBase && attacker.bernoulliAttribute(OvertureAttributes.defns.accuracy))
            }
        ) return
        event.isCanceled = true
        if (OvertureAttributes.config.attributes.evasionChanceIFrames) {
            victim.lastDamage = amount
            victim.maxHurtResistantTime = victim.getEntityAttribute(OvertureAttributes.defns.iFrames)
                .attributeValue.roundToInt() * 2 // only the first half of hurt resistant time actually grants immunity
            victim.hurtResistantTime = victim.maxHurtResistantTime
        }
        if (OvertureAttributes.config.attributes.evasionChanceDodgeSound) {
            victim.world.playSound(
                null, victim.posX, victim.posY, victim.posZ, OvertureAttributes.defns.soundEvasionDodge,
                victim.soundCategory, 1F, 1F + 0.2143F * victim.world.rand.nextFloat()
            )
        }
    }

    private fun onLivingAttackLate(event: LivingAttackEvent) { // handles i-frames
        val entity = event.entityLiving
        entity.maxHurtResistantTime = entity.getEntityAttribute(OvertureAttributes.defns.iFrames)
            .attributeValue.roundToInt()
    }

    private fun onArmourCalculations(event: ArmourCalculationsEvent) { // handles armour pen
        val attacker = event.damageSource.trueSource
        if (attacker !is EntityLivingBase) return
        val mod = attacker.getEntityAttribute(OvertureAttributes.defns.armourPen).attributeValue.toFloat()
        if (mod <= 0F) return
        event.armour -= mod
    }

    private fun onLivingHurtEarliest(event: LivingHurtEvent) { // handles mob crits
        val source = event.source
        val attacker = source.trueSource
        if (
            attacker != null && !attacker.world.isRemote && OvertureAttributes.config.mechanics.mobsCanCrit &&
            attacker is EntityLivingBase && source.damageType == "mob" &&
            attacker.bernoulliAttribute(OvertureAttributes.defns.critChance)
        ) {
            cachedIsCritical = true
            event.amount = (event.amount *
                attacker.getAttributePercentageValue(OvertureAttributes.defns.critDamage).toFloat())
                .coerceAtLeast(0F)
        } else {
            cachedIsCritical = false
        }
    }

    private fun onLivingHurtEarly(event: LivingHurtEvent) { // handles damage modifiers as well as mob crits
        cachedPreModDamage = event.amount
        val source = event.source
        if (
            !OvertureAttributes.config.attributeBehaviour.modifyUnmodifiableDamage &&
            source.isUnmodifiableDamage(event.amount)
        ) return

        val victim = event.entityLiving
        var modIn = victim.getAttributePercentageValue(OvertureAttributes.defns.damageTaken).toFloat()
        if (source.isMagicDamage) {
            modIn = OvertureAttributes.config.attributeBehaviour.compoundIncomingDamage.compound(
                FloatArithmetic, modIn,
                victim.getAttributePercentageValue(OvertureAttributes.defns.magicDamageTaken).toFloat()
            )
        }

        var modOut: Float
        val attacker = source.trueSource
        if (attacker is EntityLivingBase) {
            modOut = attacker.getAttributePercentageValue(OvertureAttributes.defns.damageDealt).toFloat()
            if (source.isMagicDamage) {
                modOut = OvertureAttributes.config.attributeBehaviour.compoundOutgoingDamage.compound(
                    FloatArithmetic, modIn,
                    victim.getAttributePercentageValue(OvertureAttributes.defns.magicDamageDealt).toFloat()
                )
            }
        } else {
            modOut = 1F
        }

        event.amount = (event.amount *
            OvertureAttributes.config.attributeBehaviour.compoundTotalDamage.compound(FloatArithmetic, modIn, modOut))
            .coerceAtLeast(0F)
    }

    private fun onLivingHurtLatest(event: LivingHurtEvent) { // handles life steal
        val victim = event.entityLiving
        val source = event.source
        val attacker = source.trueSource
        if (cachedIsCritical) {
            val world = victim.world
            if (!world.isRemote && world is WorldServer) {
                world.playSound(
                    null, victim.posX, victim.posY, victim.posZ, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT,
                    attacker?.soundCategory ?: victim.soundCategory, 1F, 1F
                )
                world.entityTracker.sendToTrackingAndSelf(victim, SPacketAnimation(victim, 4))
            }
        }

        val damage = if (OvertureAttributes.config.attributeBehaviour.lifeStealAfterModifiers) {
            event.amount
        } else {
            cachedPreModDamage
        }
        if (damage <= 0F) return
        if (attacker !is EntityLivingBase) return
        var lifeSteal = attacker.getAttributePercentageValue(OvertureAttributes.defns.lifeSteal).toFloat()
        if (source.isMagicDamage) {
            lifeSteal += attacker.getAttributePercentageValue(OvertureAttributes.defns.magicLifeSteal).toFloat()
        }
        if (lifeSteal <= 0F) return
        val healAmount = if (OvertureAttributes.config.attributeBehaviour.lifeStealOverkill) {
            lifeSteal * damage
        } else {
            (lifeSteal * damage).coerceAtMost(event.entityLiving.health)
        }
        if (healAmount <= 0F) return
        attacker.heal(healAmount)
    }

    private fun onLivingHealEarly(event: LivingHealEvent) { // handles healing modifiers
        event.amount = (event.amount *
            event.entityLiving.getAttributePercentageValue(OvertureAttributes.defns.healingReceived).toFloat())
            .coerceAtLeast(0F)
    }
}
