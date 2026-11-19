package net.minepact.supernova.core.global.commands.staff

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.commands.arguments.ExpectedArgument
import net.minepact.supernova.api.commands.arguments.Provider
import net.minepact.supernova.api.commands.arguments.types.composite.UserArgumentType
import net.minepact.supernova.api.minecraft.player.User
import net.minepact.supernova.api.minecraft.player.VanishManager
import net.minepact.supernova.api.permissions.Permission

class VanishCommand : Command(
    name = "vanish",
    description = "Provides a user's data to the sender.",
    permission = Permission("nexus.admin.info"),
    aliases = listOf("v"),
    usage = CommandUsage(
        label = "vanish",
        arguments = listOf<ExpectedArgument<*>>(
            ExpectedArgument(
                name = "user",
                type = UserArgumentType,
                contextualProvider = { context -> Provider.CONFIG_FILES(context.sender) },
                optional = true
            )
        )
    )
) {
    override fun execute(user: User, args: CommandArguments): CommandResult {
        val target: User = args.getOrNull("user") ?: user

        target.data.vanished = !target.data.vanished

        if (target.data.vanished) {
            VanishManager.remove(target)
            target.sendMessage {
                append("<red>You are no longer vanished.")
                build()
            }
        } else {
            VanishManager.add(target)
            target.sendMessage {
                append("<green>You are now vanished.")
                build()
            }
        }

        return CommandResult.SUCCESS
    }
}