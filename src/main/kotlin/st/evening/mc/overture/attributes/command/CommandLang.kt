package st.evening.mc.overture.attributes.command

import st.evening.mc.overture.attributes.OvertureAttributesConst

object CommandLang {
    const val LANG_BASE: String = "${OvertureAttributesConst.MOD_ID}.commands"
    const val LANG_GENERIC: String = "$LANG_BASE.generic"
    const val LANG_INVALID_UUID: String = "$LANG_GENERIC.invalidUuid"
    const val LANG_NOT_LIVING: String = "$LANG_GENERIC.notLiving"
    const val LANG_NO_SUCH_ATTRIBUTE: String = "$LANG_GENERIC.noSuchAttribute"
    const val LANG_NO_SUCH_MODIFIER: String = "$LANG_GENERIC.noSuchModifier"
    const val LANG_BAD_MODIFIER_OPERATION: String = "$LANG_GENERIC.badModifierOperation"
}
