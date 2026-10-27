package st.evening.mc.overture.attributes

import st.evening.mc.overture.attributes.util.Compounder
import st.evening.mc.prelude.api.config.json.JsonConfig

class AttributesConfig(config: JsonConfig.ConfigObject) {
    val mechanics: MechanicsSection
        by config.obj("Configuration for game mechanic changes", factory = ::MechanicsSection)

    class MechanicsSection(config: JsonConfig.ConfigObject) {
        val disableVanillaCrits: Boolean by config.bool(
            false,
            """
            If enabled, vanilla critical hits will never register.
            This is useful if you want the Critical Hit Chance attribute to be the only source of critical hits.
            """.trimIndent()
        )
        val mobsCanCrit: Boolean by config.bool(
            true, "If enabled, mobs will be able to deal random critical hits if they have the attributes to do it.",
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_WORLD_RESTART
        )
        val renderIFramesRed: Boolean by config.bool(
            true,
            "If enabled, the red flash effect when an entity is hurt will last as long as its damage immunity frames."
        )
        val baseCreativeFlightSpeed: Float by config.float(
            -1F,
            """
            If set to a non-negative value, sets all player entities' creative flight speeds to that value when they're initialized.
            This includes when a player logs into a server for the first time, as well as whenever they respawn after dying.
            Note that this speed can be changed after the fact, e.g. by other mods or by the spectator mode scrolling mechanic.
            The value is expressed in a somewhat arbitrary unit and is doubled while sprinting; the vanilla value is 0.05.
            """.trimIndent()
        )
    }

    val attributeBehaviour: AttributeBehaviourSection
        by config.obj("Configuration for general attribute behaviours", factory = ::AttributeBehaviourSection)

    class AttributeBehaviourSection(config: JsonConfig.ConfigObject) {
        val compoundIncomingDamage: Compounder by config.enum(
            Compounder.ADDITIVE,
            """
            How should different incoming damage modifiers be compounded?
            For example, how does Damage Taken interact with Magic Damage Taken?
            """.trimIndent()
        )
        val compoundOutgoingDamage: Compounder by config.enum(
            Compounder.ADDITIVE,
            """
            How should different outgoing damage modifiers be compounded?
            For example, how does Damage Dealt interact with Magic Damage Dealt?
            """.trimIndent()
        )
        val compoundTotalDamage: Compounder by config.enum(
            Compounder.MULTIPLICATIVE,
            """
            How should incoming and outgoing damage modifiers be compounded?
            For example, how does Damage Dealt on the attacker interact with Damage Taken on the target?
            """.trimIndent()
        )
        val modifyUnmodifiableDamage: Boolean by config.bool(
            false,
            """
            If enabled, damage instances that are meant to have a fixed amount (e.g. starvation or Blood Magic soul network drain)
            will be modified by attribute-based damage modifiers.
            """.trimIndent()
        )
        val lifeStealAfterModifiers: Boolean by config.bool(
            true,
            """
            If enabled, healing from life steal effects (e.g. Life Steal, Magic Life Steal) will be calculated based on how much
            damage is actually dealt to a target *after* damage modifiers (e.g. the Damage Taken attribute) are applied.
            """.trimIndent()
        )
        val lifeStealOverkill: Boolean by config.bool(
            false,
            """
            If enabled, healing from life steal effects (e.g. Life Steal, Magic Life Steal) will include "overkill" damage dealt
            in excess of the target's remaining health pool.
            """.trimIndent()
        )
    }

    val attributes: AttributesSection
        by config.obj("Configuration for individual entity attributes", factory = ::AttributesSection)

    class AttributesSection(config: JsonConfig.ConfigObject) {
        companion object {
            private const val BIG_INT: Int = 1000000
            private const val BIG_NUM: Double = BIG_INT.toDouble()
            private const val BIG_PCT: Double = BIG_NUM * 100.0
        }

        val damageTakenBase: Double by config.double(
            1.0,
            """
            The base value for the Damage Taken attribute.
            This modifies all incoming damage taken by an entity.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of incoming damage taken.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val damageTakenMin: Double by config.double(
            0.0, "The minimum value for the Damage Taken attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val damageTakenMax: Double by config.double(
            BIG_PCT, "The maximum value for the Damage Taken attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val damageDealtBase: Double by config.double(
            1.0,
            """
            The base value for the Damage Dealt attribute.
            This modifies all outgoing damage dealt by an entity.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of outgoing damage dealt.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val damageDealtMin: Double by config.double(
            0.0, "The minimum value for the Damage Dealt attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val damageDealtMax: Double by config.double(
            BIG_PCT, "The maximum value for the Damage Dealt attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val magicDamageTakenBase: Double by config.double(
            1.0,
            """
            The base value for the Magic Damage Taken attribute.
            This is analogous to the Damage Taken attribute, but only applies to magic damage.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of incoming magic damage taken.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val magicDamageTakenMin: Double by config.double(
            0.0, "The minimum value for the Magic Damage Taken attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val magicDamageTakenMax: Double by config.double(
            BIG_PCT, "The maximum value for the Magic Damage Taken attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val magicDamageDealtBase: Double by config.double(
            1.0,
            """
            The base value for the Magic Damage Dealt attribute.
            This is analogous to the Damage Dealt attribute, but only applies to magic damage.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of outgoing magic damage dealt.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val magicDamageDealtMin: Double by config.double(
            0.0, "The minimum value for the Magic Damage Dealt attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val magicDamageDealtMax: Double by config.double(
            BIG_PCT, "The maximum value for the Magic Damage Dealt attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val critChanceBase: Double by config.double(
            0.0,
            """
            The base value for the Critical Hit Chance attribute.
            This adds a random chance for non-critical hits to become critical.
            Note that mobs cannot deal critical hits in vanilla! Enable the mechanic in the config if you want this.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 0 for a 0% chance of a critical hit.
            """.trimIndent(),
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val critChanceMin: Double by config.double(
            0.0, "The minimum value for the Critical Hit Chance attribute.",
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val critChanceMax: Double by config.double(
            1.0, "The maximum value for the Critical Hit Chance attribute.",
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val critDamageBase: Double by config.double(
            0.5,
            """
            The base value for the Critical Hit Damage attribute.
            This is the amount of bonus damage dealt by critical hits.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 0.5 for a 50% damage increase to critical hits.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val critDamageMin: Double by config.double(
            0.0, "The minimum value for the Critical Hit Damage attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val critDamageMax: Double by config.double(
            BIG_PCT, "The maximum value for the Critical Hit Damage attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val healingReceivedBase: Double by config.double(
            1.0,
            """
            The base value for the Healing Received attribute.
            This modifies all incoming healing received by an entity.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of incoming healing received.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val healingReceivedMin: Double by config.double(
            0.0, "The minimum value for the Healing Received attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val healingReceivedMax: Double by config.double(
            BIG_PCT, "The maximum value for the Healing Received attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val healthRegenBase: Double by config.double(
            0.0,
            """
            The base value for the Health Regeneration attribute.
            This grants passive flat health regeneration per second (on top of existing natural regen) to an entity.
            Note that the health regenerated is further modified by the Healing Received attribute!
            By default, this is 0 for no passive health regeneration.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val healthRegenMin: Double by config.double(
            0.0, "The minimum value for the Health Regeneration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val healthRegenMax: Double by config.double(
            BIG_NUM, "The maximum value for the Health Regeneration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val lifeStealBase: Double by config.double(
            0.0,
            """
            The base value for the Life Steal attribute.
            This converts a portion of outgoing damage to healing for the attacking entity.
            Note that the health stolen is further modified by the Healing Received attribute!
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 0 for 0% of outgoing damage converted to healing.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val lifeStealMin: Double by config.double(
            0.0, "The minimum value for the Life Steal attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val lifeStealMax: Double by config.double(
            BIG_PCT, "The maximum value for the Life Steal attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val magicLifeStealBase: Double by config.double(
            0.0,
            """
            The base value for the Magic Life Steal attribute.
            This is analogous to the Life Steal attribute, but only applies to magic damage.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 0 for 0% of outgoing magic damage converted to healing.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val magicLifeStealMin: Double by config.double(
            0.0, "The minimum value for the Magic Life Steal attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val magicLifeStealMax: Double by config.double(
            BIG_PCT, "The maximum value for the Magic Life Steal attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val armourPenBase: Double by config.double(
            0.0,
            """
            The base value for the Armour Penetration attribute.
            This causes outgoing damage instances to ignore a flat amount of the target's armour.
            By default, this is 0 for no armour ignored.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val armourPenMin: Double by config.double(
            0.0, "The minimum value for the Armour Penetration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val armourPenMax: Double by config.double(
            BIG_NUM, "The maximum value for the Armour Penetration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val evasionChanceBase: Double by config.double(
            0.0,
            """
            The base value for the Evasion Chance attribute.
            This adds a chance to completely ignore incoming damage instances.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 0 for a 0% chance to evade.
            """.trimIndent(),
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val evasionChanceMin: Double by config.double(
            0.0, "The minimum value for the Evasion Chance attribute.",
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val evasionChanceMax: Double by config.double(
            1.0, "The maximum value for the Evasion Chance attribute.",
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val evasionChanceDodgesNonEntity: Boolean by config.bool(
            false, "If enabled, Evasion Chance can be used to dodge non-entity-based damage instances."
        )
        val evasionChanceDodgesUnmodifiable: Boolean by config.bool(
            false,
            """
            If enabled, Evasion Chance can be used to dodge damage instances that are meant to have a fixed amount (e.g. starvation
            or Blood Magic soul network drain).
            """.trimIndent()
        )
        val evasionChanceIFrames: Boolean by config.bool(
            false, "If enabled, successful dodges by Evasion Chance apply immunity frames as if the hit was successful."
        )
        val evasionChanceDodgeSound: Boolean by config.bool(
            true, "If enabled, a sound is played whenever a damage instance is successfully dodged by Evasion Chance."
        )

        val accuracyBase: Double by config.double(
            0.0,
            """
            The base value for the Accuracy attribute.
            This adds a chance for each outgoing damage instance to pierce through evasion to hit an enemy.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 0 for a 0% chance to pierce evasion.
            """.trimIndent(),
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val accuracyMin: Double by config.double(
            0.0, "The minimum value for the Accuracy attribute.",
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val accuracyMax: Double by config.double(
            1.0, "The maximum value for the Accuracy attribute.",
            minValue = 0.0, maxValue = 1.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val iFramesBase: Int by config.int(
            10,
            """
            The base value for the Immunity Frames attribute.
            This controls the number of ticks for which an entity is resistant to further damage after being hit.
            By default, this is 10 for half a second of resistance, which is the vanilla behaviour.
            """.trimIndent(),
            minValue = 0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val iFramesMin: Int by config.int(
            0, "The minimum value for the Immunity Frames attribute.",
            minValue = 0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val iFramesMax: Int by config.int(
            BIG_INT, "The maximum value for the Immunity Frames attribute.",
            minValue = 0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val buffDurationBase: Double by config.double(
            1.0,
            """
            The base value for the Buff Duration attribute.
            This modifies the duration of positive status effects when they're applied.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of the buff's duration.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val buffDurationMin: Double by config.double(
            0.0, "The minimum value for the Buff Duration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val buffDurationMax: Double by config.double(
            BIG_PCT, "The maximum value for the Buff Duration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val buffDurationCurableOnly: Boolean by config.bool(
            true, "If enabled, Buff Duration only applies to status effects that can be cured (e.g. by drinking milk)."
        )

        val debuffDurationBase: Double by config.double(
            1.0,
            """
            The base value for the Debuff Duration attribute.
            This modifies the duration of negative status effects when they're applied.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of the debuff's duration.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val debuffDurationMin: Double by config.double(
            0.0, "The minimum value for the Debuff Duration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val debuffDurationMax: Double by config.double(
            BIG_PCT, "The maximum value for the Debuff Duration attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val debuffDurationCurableOnly: Boolean by config.bool(
            true,
            "If enabled, Debuff Duration only applies to status effects that can be cured (e.g. by drinking milk)."
        )

        val exhaustionBase: Double by config.double(
            1.0,
            """
            The base value for the Exhaustion attribute.
            This reduces the amount of food exhaustion induced by all activities (including natural player regen).
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% food exhaustion.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val exhaustionMin: Double by config.double(
            0.0, "The minimum value for the Exhaustion attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val exhaustionMax: Double by config.double(
            BIG_PCT, "The maximum value for the Exhaustion attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val xpGainedBase: Double by config.double(
            1.0,
            """
            The base value for the Experience Gained attribute.
            This modifies the amount of experience gained by a player when picking up an experience orb.
            This could cause infinite feedback loops if there are ways to turn player experience back into orbs!
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of orb experience gained.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val xpGainedMin: Double by config.double(
            0.0, "The minimum value for the Experience Gained attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val xpGainedMax: Double by config.double(
            BIG_PCT, "The maximum value for the Experience Gained attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )

        val flightSpeedBase: Double by config.double(
            1.0,
            """
            The base value for the Flight Speed attribute.
            This modifies the movement speed of players in creative flight.
            This is a percentage attribute, so the base value should not be modified by other mods!
            By default, this is 1 for 100% of orb experience gained.
            """.trimIndent(),
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val flightSpeedMin: Double by config.double(
            0.0, "The minimum value for the Flight Speed attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
        val flightSpeedMax: Double by config.double(
            BIG_PCT, "The maximum value for the Flight Speed attribute.",
            minValue = 0.0,
            restartRequirement = JsonConfig.RestartRequirement.REQUIRES_MC_RESTART
        )
    }
}
