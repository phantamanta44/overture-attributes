package st.evening.mc.overture.attributes.command

import net.minecraft.command.CommandBase
import net.minecraft.command.CommandException
import net.minecraft.command.EntityNotFoundException
import net.minecraft.command.ICommandSender
import net.minecraft.command.NumberInvalidException
import net.minecraft.command.WrongUsageException
import net.minecraft.entity.EntityLivingBase
import net.minecraft.entity.ai.attributes.AttributeModifier
import net.minecraft.server.MinecraftServer
import net.minecraft.util.math.BlockPos
import st.evening.mc.overture.attributes.util.PersistHelper
import java.util.UUID

object AddModCommand : CommandBase() {
    private const val LANG_BASE: String = "${CommandLang.LANG_BASE}.addmod"
    private const val LANG_USAGE: String = "$LANG_BASE.usage"
    private const val LANG_SUCCESS: String = "$LANG_BASE.success"
    private const val LANG_SUCCESS_REPLACED: String = "$LANG_SUCCESS.replaced"

    override fun getName(): String = "overtureattributes-addmod"

    override fun getUsage(sender: ICommandSender): String = LANG_USAGE

    override fun getRequiredPermissionLevel(): Int = 2

    override fun isUsernameIndex(args: Array<String>, index: Int): Boolean = index == 0

    override fun getTabCompletions(
        server: MinecraftServer,
        sender: ICommandSender,
        args: Array<String>,
        targetPos: BlockPos?
    ): List<String> {
        if (args.size !in 1..7) return emptyList()
        if (args.size == 1) {
            return getListOfStringsMatchingLastWord(args, *server.onlinePlayerNames)
        }
        val entity = try {
            getEntity(server, sender, args[0], EntityLivingBase::class.java)
        } catch (_: EntityNotFoundException) {
            return emptyList()
        }
        if (args.size == 2) {
            return getListOfStringsMatchingLastWord(args, entity.attributeMap.allAttributes.map { it.attribute.name })
        }
        val attribute = entity.attributeMap.getAttributeInstanceByName(args[1]) ?: return emptyList()
        return when (args.size) {
            3 -> getListOfStringsMatchingLastWord(args, attribute.modifiers.map { it.id })
            6 -> getListOfStringsMatchingLastWord(args, "0", "1", "2")
            7 -> getListOfStringsMatchingLastWord(args, "true", "false")
            else -> emptyList()
        }
    }

    override fun execute(server: MinecraftServer, sender: ICommandSender, args: Array<String>) {
        if (args.size !in 6..7) throw WrongUsageException(LANG_USAGE)
        val entity = getEntity(server, sender, args[0])
        if (entity !is EntityLivingBase) {
            throw CommandException(CommandLang.LANG_NOT_LIVING)
        }
        val attribute = entity.attributeMap.getAttributeInstanceByName(args[1])
            ?: throw CommandException(CommandLang.LANG_NO_SUCH_ATTRIBUTE, args[1])
        val modifierId = try {
            UUID.fromString(args[2])
        } catch (_: IllegalArgumentException) {
            throw CommandException(CommandLang.LANG_INVALID_UUID, args[2])
        }
        val modifierName = args[3]
        val amount = parseDouble(args[4])
        val operation = parseInt(args[5])
        if (operation !in 0..2) {
            throw NumberInvalidException(CommandLang.LANG_BAD_MODIFIER_OPERATION, args[5])
        }
        if (args.size == 7 && parseBoolean(args[6])) {
            PersistHelper.markForPersist(entity, attribute.attribute, modifierId)
        } else {
            PersistHelper.unmarkForPersist(entity, attribute.attribute, modifierId)
        }
        if (attribute.getModifier(modifierId) != null) {
            attribute.removeModifier(modifierId)
            attribute.applyModifier(AttributeModifier(modifierId, modifierName, amount, operation))
            notifyCommandListener(sender, this, LANG_SUCCESS_REPLACED, modifierId)
        } else {
            attribute.applyModifier(AttributeModifier(modifierId, modifierName, amount, operation))
            notifyCommandListener(sender, this, LANG_SUCCESS, modifierId)
        }
    }
}
