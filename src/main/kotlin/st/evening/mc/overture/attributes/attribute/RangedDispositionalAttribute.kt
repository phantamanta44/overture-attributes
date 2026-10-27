package st.evening.mc.overture.attributes.attribute

import net.minecraft.entity.ai.attributes.IAttribute
import net.minecraft.entity.ai.attributes.RangedAttribute

open class RangedDispositionalAttribute(
    parent: IAttribute?,
    name: String,
    defaultBaseValue: Double,
    minValue: Double,
    maxValue: Double,
    override val disposition: AttributeDisposition
) : RangedAttribute(parent, name, defaultBaseValue, minValue, maxValue), DispositionalAttribute
