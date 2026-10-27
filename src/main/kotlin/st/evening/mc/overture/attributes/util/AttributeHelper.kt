package st.evening.mc.overture.attributes.util

import net.minecraft.client.Minecraft
import net.minecraft.client.resources.I18n
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.ai.attributes.AttributeModifier
import net.minecraft.entity.ai.attributes.IAttribute
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.item.ItemStack
import net.minecraft.util.text.TextFormatting
import net.minecraftforge.common.util.Constants
import st.evening.mc.overture.attributes.attribute.AttributeDisposition
import st.evening.mc.overture.attributes.attribute.DispositionalAttribute
import st.evening.mc.overture.attributes.attribute.PercentageAttribute
import st.evening.mc.overture.attributes.attribute.getAttributePercentageValue
import st.evening.mc.prelude.api.util.game.ClientSide
import java.util.Random

object AttributeHelper {
    @ClientSide.Physical
    fun getDispositionColour(
        attribute: IAttribute,
        positive: TextFormatting,
        negative: TextFormatting
    ): TextFormatting {
        if (attribute !is DispositionalAttribute) {
            return positive // assume non-dispositional attributes are positive, as in vanilla
        }
        return when ((attribute as DispositionalAttribute).disposition) {
            AttributeDisposition.POSITIVE -> positive
            AttributeDisposition.NEGATIVE -> negative
            AttributeDisposition.NEUTRAL -> TextFormatting.GRAY
        }
    }

    @ClientSide.Physical
    fun getDispositionColour(
        player: EntityPlayer?,
        attrName: String,
        positive: TextFormatting,
        negative: TextFormatting
    ): TextFormatting = getDispositionColour(
        ((player ?: Minecraft.getMinecraft().player ?: return TextFormatting.GRAY).attributeMap
            .getAttributeInstanceByName(attrName) ?: return TextFormatting.GRAY).attribute,
        positive,
        negative
    )
}

fun Random.bernoulli(probability: Double): Boolean =
    probability > 0.0 && (probability >= 1.0 || nextDouble() < probability)

fun EntityLivingBase.bernoulliAttribute(attribute: PercentageAttribute): Boolean =
    world.rand.bernoulli(getAttributePercentageValue(attribute))

@ClientSide.Physical
fun AttributeModifier.formatValue(attributeName: String): String = I18n.format(
    (if (amount < 0) "attribute.modifier.plus." else "attribute.modifier.take.") + operation,
    when (operation) {
        Constants.AttributeModifierOperation.ADD_MULTIPLE, Constants.AttributeModifierOperation.MULTIPLY ->
            ItemStack.DECIMALFORMAT.format(amount * 100.0)
        else -> ItemStack.DECIMALFORMAT.format(amount)
    },
    I18n.format("attribute.name.$attributeName")
)
