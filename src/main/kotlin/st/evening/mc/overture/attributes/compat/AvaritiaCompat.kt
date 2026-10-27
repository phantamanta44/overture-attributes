package st.evening.mc.overture.attributes.compat

import morph.avaritia.util.DamageSourceInfinitySword
import net.minecraft.util.DamageSource
import st.evening.mc.prelude.api.util.game.RequireMod
import st.evening.mc.prelude.api.util.game.ifModLoaded

interface AvaritiaCompat {
    companion object : AvaritiaCompat by ifModLoaded(AvaritiaCompat.MOD_ID, ::Impl) ?: Noop {
        const val MOD_ID: String = "avaritia"
    }

    fun isInfinityDamage(source: DamageSource): Boolean

    object Noop : AvaritiaCompat {
        override fun isInfinityDamage(source: DamageSource): Boolean = false
    }

    @RequireMod(MOD_ID)
    class Impl : AvaritiaCompat {
        override fun isInfinityDamage(source: DamageSource): Boolean = source is DamageSourceInfinitySword
    }
}
