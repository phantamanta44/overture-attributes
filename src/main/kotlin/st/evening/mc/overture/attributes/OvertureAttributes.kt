package st.evening.mc.overture.attributes

import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.ai.attributes.RangedAttribute
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.util.SoundEvent
import net.minecraftforge.event.entity.EntityEvent
import net.minecraftforge.fml.common.event.FMLServerStartingEvent
import org.apache.logging.log4j.Logger
import st.evening.mc.overture.attributes.attribute.AttributeDisposition
import st.evening.mc.overture.attributes.attribute.PercentageAttribute
import st.evening.mc.overture.attributes.attribute.RangedDispositionalAttribute
import st.evening.mc.overture.attributes.command.AddModCommand
import st.evening.mc.overture.attributes.command.ListModsCommand
import st.evening.mc.overture.attributes.command.RemoveModCommand
import st.evening.mc.overture.attributes.handler.DamageHandler
import st.evening.mc.overture.attributes.handler.EntityHandler
import st.evening.mc.overture.attributes.handler.TickHandler
import st.evening.mc.prelude.api.PreludeMod
import st.evening.mc.prelude.api.config.json.JsonConfig
import st.evening.mc.prelude.api.config.json.defaultInit
import st.evening.mc.prelude.api.newModLogger
import st.evening.mc.prelude.api.registration.ModRegistrar
import st.evening.mc.prelude.api.registration.on
import st.evening.mc.prelude.api.registration.soundEvent
import st.evening.mc.prelude.loader.PreludeLoader

@PreludeLoader.Load(OvertureAttributesConst.MOD_ID)
object OvertureAttributes : PreludeMod<AttributesDefns> {
    override val modId: String = OvertureAttributesConst.MOD_ID
    val logger: Logger = newModLogger()
    private val configJson: JsonConfig = JsonConfig(OvertureAttributesConst.MOD_ID)
    val config: AttributesConfig = AttributesConfig(configJson.root)
    val defns: AttributesDefns by PreludeLoader.inject()

    override fun register(reg: ModRegistrar): AttributesDefns {
        configJson.defaultInit(reg)
        return AttributesDefns(reg)
    }
}

private inline fun <T : RangedAttribute> newAttribute(name: String, description: String, factory: () -> T): T = try {
    factory().apply {
        setDescription(description)
        setShouldWatch(true)
    }
} catch (e: Exception) {
    throw IllegalStateException("Failed to initialize attribute: $name", e)
}

class AttributesDefns(reg: ModRegistrar) {
    companion object {
        private fun newRangedAttribute(
            name: String,
            description: String,
            defaultBaseValue: Double,
            minValue: Double,
            maxValue: Double,
            disposition: AttributeDisposition
        ): RangedDispositionalAttribute = newAttribute(name, description) {
            RangedDispositionalAttribute(
                null, "${OvertureAttributesConst.MOD_ID}.$name", defaultBaseValue, minValue, maxValue, disposition
            )
        }

        private fun newPercentageAttribute(
            name: String,
            description: String,
            defaultBasePct: Double,
            minPct: Double,
            maxPct: Double,
            disposition: AttributeDisposition
        ): PercentageAttribute = newAttribute(name, description) {
            PercentageAttribute(
                null, "${OvertureAttributesConst.MOD_ID}.$name", defaultBasePct, minPct, maxPct, disposition
            )
        }
    }

    val damageTaken: PercentageAttribute = newPercentageAttribute(
        "damageTaken",
        "Damage Taken",
        OvertureAttributes.config.attributes.damageTakenBase,
        OvertureAttributes.config.attributes.damageTakenMin,
        OvertureAttributes.config.attributes.damageTakenMax,
        AttributeDisposition.NEGATIVE
    )
    val damageDealt: PercentageAttribute = newPercentageAttribute(
        "damageDealt",
        "Damage Dealt",
        OvertureAttributes.config.attributes.damageDealtBase,
        OvertureAttributes.config.attributes.damageDealtMin,
        OvertureAttributes.config.attributes.damageDealtMax,
        AttributeDisposition.POSITIVE
    )
    val magicDamageTaken: PercentageAttribute = newPercentageAttribute(
        "magicDamageTaken",
        "Magic Damage Taken",
        OvertureAttributes.config.attributes.magicDamageTakenBase,
        OvertureAttributes.config.attributes.magicDamageTakenMin,
        OvertureAttributes.config.attributes.magicDamageTakenMax,
        AttributeDisposition.NEGATIVE
    )
    val magicDamageDealt: PercentageAttribute = newPercentageAttribute(
        "magicDamageDealt",
        "Magic Damage Dealt",
        OvertureAttributes.config.attributes.magicDamageDealtBase,
        OvertureAttributes.config.attributes.magicDamageDealtMin,
        OvertureAttributes.config.attributes.magicDamageDealtMax,
        AttributeDisposition.POSITIVE
    )
    val critChance: PercentageAttribute = newPercentageAttribute(
        "critChance",
        "Critical Hit Chance",
        OvertureAttributes.config.attributes.critChanceBase,
        OvertureAttributes.config.attributes.critChanceMin,
        OvertureAttributes.config.attributes.critChanceMax,
        AttributeDisposition.POSITIVE
    )
    val critDamage: PercentageAttribute = newPercentageAttribute(
        "critDamage",
        "Critical Hit Damage",
        OvertureAttributes.config.attributes.critDamageBase,
        OvertureAttributes.config.attributes.critDamageMin,
        OvertureAttributes.config.attributes.critDamageMax,
        AttributeDisposition.POSITIVE
    )
    val healingReceived: PercentageAttribute = newPercentageAttribute(
        "healingReceived",
        "Healing Received",
        OvertureAttributes.config.attributes.healingReceivedBase,
        OvertureAttributes.config.attributes.healingReceivedMin,
        OvertureAttributes.config.attributes.healingReceivedMax,
        AttributeDisposition.POSITIVE
    )
    val healthRegen: RangedDispositionalAttribute = newRangedAttribute(
        "healthRegen",
        "Health Regeneration",
        OvertureAttributes.config.attributes.healthRegenBase,
        OvertureAttributes.config.attributes.healthRegenMin,
        OvertureAttributes.config.attributes.healthRegenMax,
        AttributeDisposition.POSITIVE
    )
    val lifeSteal: PercentageAttribute = newPercentageAttribute(
        "lifeSteal",
        "Life Steal",
        OvertureAttributes.config.attributes.lifeStealBase,
        OvertureAttributes.config.attributes.lifeStealMin,
        OvertureAttributes.config.attributes.lifeStealMax,
        AttributeDisposition.POSITIVE
    )
    val magicLifeSteal: PercentageAttribute = newPercentageAttribute(
        "magicLifeSteal",
        "Magic Life Steal",
        OvertureAttributes.config.attributes.magicLifeStealBase,
        OvertureAttributes.config.attributes.magicLifeStealMin,
        OvertureAttributes.config.attributes.magicLifeStealMax,
        AttributeDisposition.POSITIVE
    )
    val armourPen: RangedDispositionalAttribute = newRangedAttribute(
        "armourPen",
        "Armour Penetration",
        OvertureAttributes.config.attributes.armourPenBase,
        OvertureAttributes.config.attributes.armourPenMin,
        OvertureAttributes.config.attributes.armourPenMax,
        AttributeDisposition.POSITIVE
    )
    val evasionChance: PercentageAttribute = newPercentageAttribute(
        "evasionChance",
        "Evasion Chance",
        OvertureAttributes.config.attributes.evasionChanceBase,
        OvertureAttributes.config.attributes.evasionChanceMin,
        OvertureAttributes.config.attributes.evasionChanceMax,
        AttributeDisposition.POSITIVE
    )
    val accuracy: PercentageAttribute = newPercentageAttribute(
        "accuracy",
        "Accuracy",
        OvertureAttributes.config.attributes.accuracyBase,
        OvertureAttributes.config.attributes.accuracyMin,
        OvertureAttributes.config.attributes.accuracyMax,
        AttributeDisposition.POSITIVE
    )
    val iFrames: RangedDispositionalAttribute = newRangedAttribute(
        "iFrames",
        "Immunity Frames",
        OvertureAttributes.config.attributes.iFramesBase.toDouble(),
        OvertureAttributes.config.attributes.iFramesMin.toDouble(),
        OvertureAttributes.config.attributes.iFramesMax.toDouble(),
        AttributeDisposition.POSITIVE
    )
    val buffDuration: PercentageAttribute = newPercentageAttribute(
        "buffDuration",
        "Buff Duration",
        OvertureAttributes.config.attributes.buffDurationBase,
        OvertureAttributes.config.attributes.buffDurationMin,
        OvertureAttributes.config.attributes.buffDurationMax,
        AttributeDisposition.POSITIVE
    )
    val debuffDuration: PercentageAttribute = newPercentageAttribute(
        "debuffDuration",
        "Debuff Duration",
        OvertureAttributes.config.attributes.debuffDurationBase,
        OvertureAttributes.config.attributes.debuffDurationMin,
        OvertureAttributes.config.attributes.debuffDurationMax,
        AttributeDisposition.NEGATIVE
    )
    val exhaustion: PercentageAttribute = newPercentageAttribute(
        "exhaustion",
        "Exhaustion",
        OvertureAttributes.config.attributes.exhaustionBase,
        OvertureAttributes.config.attributes.exhaustionMin,
        OvertureAttributes.config.attributes.exhaustionMax,
        AttributeDisposition.NEGATIVE
    )
    val xpGained: PercentageAttribute = newPercentageAttribute(
        "xpGained",
        "Experience Gained",
        OvertureAttributes.config.attributes.xpGainedBase,
        OvertureAttributes.config.attributes.xpGainedMin,
        OvertureAttributes.config.attributes.xpGainedMax,
        AttributeDisposition.POSITIVE
    )
    val flightSpeed: PercentageAttribute = newPercentageAttribute(
        "flightSpeed",
        "Flight Speed",
        OvertureAttributes.config.attributes.flightSpeedBase,
        OvertureAttributes.config.attributes.flightSpeedMin,
        OvertureAttributes.config.attributes.flightSpeedMax,
        AttributeDisposition.POSITIVE
    )

    val soundEvasionDodge: SoundEvent by reg.soundEvent("entity.evasion_dodge")

    init {
        DamageHandler(reg)
        EntityHandler.init(reg)
        TickHandler.init(reg)
        reg.on<FMLServerStartingEvent> { event ->
            event.registerServerCommand(AddModCommand)
            event.registerServerCommand(RemoveModCommand)
            event.registerServerCommand(ListModsCommand)
        }
        reg.on<EntityEvent.EntityConstructing> { event ->
            val entity = event.entity
            if (entity is EntityLivingBase) {
                entity.attributeMap.run {
                    registerAttribute(damageTaken)
                    registerAttribute(damageDealt)
                    registerAttribute(magicDamageTaken)
                    registerAttribute(magicDamageDealt)
                    registerAttribute(healingReceived)
                    registerAttribute(healthRegen)
                    registerAttribute(lifeSteal)
                    registerAttribute(magicLifeSteal)
                    registerAttribute(armourPen)
                    registerAttribute(evasionChance)
                    registerAttribute(accuracy)
                    registerAttribute(iFrames)
                    registerAttribute(buffDuration)
                    registerAttribute(debuffDuration)
                    if (entity is EntityPlayer) {
                        registerAttribute(critChance)
                        registerAttribute(critDamage)
                        registerAttribute(exhaustion)
                        registerAttribute(xpGained)
                        registerAttribute(flightSpeed)
                    } else if (OvertureAttributes.config.mechanics.mobsCanCrit) {
                        registerAttribute(critChance)
                        registerAttribute(critDamage)
                    }
                }
            }
        }
    }
}
