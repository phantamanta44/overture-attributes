package st.evening.mc.overture.attributes.util

import net.minecraft.util.DamageSource
import st.evening.mc.overture.attributes.compat.AvaritiaCompat

fun DamageSource.isUnmodifiableDamage(amount: Float): Boolean = isDamageAbsolute ||
    this === DamageSource.OUT_OF_WORLD ||
    AvaritiaCompat.isInfinityDamage(this) ||
    (amount == Float.MAX_VALUE && isUnblockable && canHarmInCreative())
