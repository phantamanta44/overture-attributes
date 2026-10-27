package st.evening.mc.overture.attributes.util

import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.ai.attributes.IAttribute
import net.minecraft.nbt.NBTTagCompound
import net.minecraft.nbt.NBTTagString
import st.evening.mc.overture.attributes.OvertureAttributes
import st.evening.mc.overture.attributes.OvertureAttributesConst
import st.evening.mc.prelude.api.util.data.appendString
import st.evening.mc.prelude.api.util.data.forEachList
import st.evening.mc.prelude.api.util.data.forEachString
import st.evening.mc.prelude.api.util.data.getCompoundOrNull
import st.evening.mc.prelude.api.util.data.getListOrNull
import st.evening.mc.prelude.api.util.data.getOrCreateCompound
import st.evening.mc.prelude.api.util.data.getOrCreateList
import st.evening.mc.prelude.api.util.data.set
import java.util.UUID

object PersistHelper {
    private const val SER_PERSIST: String = $$"$${OvertureAttributesConst.MOD_ID}$persist"

    fun markForPersist(entity: EntityLivingBase, attribute: IAttribute, modifierId: UUID) {
        entity.entityData.getOrCreateCompound(SER_PERSIST).getOrCreateList(attribute.name)
            .appendString(modifierId.toString())
    }

    fun unmarkForPersist(entity: EntityLivingBase, attribute: IAttribute, modifierId: UUID) {
        val list = entity.entityData.getCompoundOrNull(SER_PERSIST)?.getListOrNull(attribute.name) ?: return
        val idString = modifierId.toString()
        val iter = list.iterator()
        while (iter.hasNext()) {
            val tag = iter.next()
            if (tag is NBTTagString && tag.string == idString) {
                iter.remove()
                return
            }
        }
    }

    fun copyPersistentModifiers(srcEntity: EntityLivingBase, dstEntity: EntityLivingBase) {
        val srcTag = srcEntity.entityData.getCompoundOrNull(SER_PERSIST) ?: return
        val dstTag = NBTTagCompound()
        val srcAttrs = srcEntity.attributeMap
        srcTag.forEachList { attributeName, srcModifierIds ->
            val srcAttr = srcAttrs.getAttributeInstanceByName(attributeName)
            if (srcAttr == null) {
                OvertureAttributes.logger.warn(
                    "Ignoring unknown attribute \"{}\" while copying persistent modifiers for {}",
                    attributeName, srcEntity.displayName
                )
                return@forEachList
            }
            val dstAttr = dstEntity.getEntityAttribute(srcAttr.attribute)
            if (dstAttr == null) {
                OvertureAttributes.logger.warn(
                    "Ignoring attribute \"{}\" which is no longer present while copying persistent modifiers for {}",
                    attributeName, srcEntity.displayName
                )
                return@forEachList
            }
            val dstModifierIds = dstTag.getOrCreateList(attributeName)
            srcModifierIds.forEachString { modifierIdStr ->
                val modifierId = try {
                    UUID.fromString(modifierIdStr)
                } catch (_: IllegalArgumentException) {
                    return@forEachString
                }
                val modifier = srcAttr.getModifier(modifierId) ?: return@forEachString
                if (dstAttr.getModifier(modifierId) != null) {
                    dstAttr.removeModifier(modifierId)
                }
                dstAttr.applyModifier(modifier)
                dstModifierIds.appendString(modifierIdStr)
            }
        }
        dstEntity.entityData[SER_PERSIST] = dstTag
    }
}
