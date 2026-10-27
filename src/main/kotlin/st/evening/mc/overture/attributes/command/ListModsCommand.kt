package st.evening.mc.overture.attributes.command

import net.minecraft.command.CommandBase
import net.minecraft.command.CommandException
import net.minecraft.command.EntityNotFoundException
import net.minecraft.command.ICommandSender
import net.minecraft.command.WrongUsageException
import net.minecraft.entity.EntityLivingBase
import net.minecraft.server.MinecraftServer
import net.minecraft.util.math.BlockPos

object ListModsCommand : CommandBase() {
    private const val LANG_BASE: String = "${CommandLang.LANG_BASE}.listmods"
    private const val LANG_USAGE: String = "$LANG_BASE.usage"
    private const val LANG_ENTRY: String = "$LANG_BASE.entry"
    private const val LANG_EMPTY: String = "$LANG_BASE.empty"

    override fun getName(): String = "overtureattributes-listmods"

    override fun getUsage(sender: ICommandSender): String = LANG_USAGE

    override fun getRequiredPermissionLevel(): Int = 2

    override fun isUsernameIndex(args: Array<String>, index: Int): Boolean = index == 0

    override fun getTabCompletions(
        server: MinecraftServer,
        sender: ICommandSender,
        args: Array<String>,
        targetPos: BlockPos?
    ): List<String> {
        if (args.size !in 1..2) return emptyList()
        if (args.size == 1) {
            return getListOfStringsMatchingLastWord(args, *server.onlinePlayerNames)
        }
        val entity = try {
            getEntity(server, sender, args[0], EntityLivingBase::class.java)
        } catch (_: EntityNotFoundException) {
            return emptyList()
        }
        return getListOfStringsMatchingLastWord(args, entity.attributeMap.allAttributes.map { it.attribute.name })
    }

    override fun execute(server: MinecraftServer, sender: ICommandSender, args: Array<String>) {
        if (args.size != 2) throw WrongUsageException(LANG_USAGE)
        val entity = getEntity(server, sender, args[0])
        if (entity !is EntityLivingBase) {
            throw CommandException(CommandLang.LANG_NOT_LIVING)
        }
        val attribute = entity.attributeMap.getAttributeInstanceByName(args[1])
            ?: throw CommandException(CommandLang.LANG_NO_SUCH_ATTRIBUTE, args[1])
        val modifiers = attribute.modifiers
        if (modifiers.isEmpty()) {
            throw CommandException(LANG_EMPTY, attribute.attribute.name)
        }
        modifiers.forEach { mod ->
            notifyCommandListener(sender, this, LANG_ENTRY, mod.id, mod.name, mod.amount, mod.operation)
        }
    }
}
