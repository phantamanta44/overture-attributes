package st.evening.mc.overture.attributes.attribute

import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.ai.attributes.IAttribute
import net.minecraft.entity.ai.attributes.IAttributeInstance

open class PercentageAttribute(
    parent: IAttribute?,
    unlocalizedName: String,
    val defaultBasePercent: Double,
    minPercent: Double,
    maxPercent: Double,
    disposition: AttributeDisposition
) : RangedDispositionalAttribute(
    parent,
    unlocalizedName,
    1.0,
    1.0 + minPercent - defaultBasePercent,
    1.0 + maxPercent - defaultBasePercent,
    disposition
)

fun IAttributeInstance.getPercentageValue(attribute: PercentageAttribute): Double =
    attributeValue - 1.0 + attribute.defaultBasePercent

fun EntityLivingBase.getAttributePercentageValue(attribute: PercentageAttribute): Double =
    (getEntityAttribute(attribute) ?: return attribute.defaultBasePercent).getPercentageValue(attribute)
