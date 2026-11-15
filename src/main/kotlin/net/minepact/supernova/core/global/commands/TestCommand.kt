package net.minepact.supernova.core.global.commands

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.minecraft.player.User
import net.minepact.supernova.api.permissions.Permission

class TestCommand : Command(
    name = "test",
    description = "",
    permission = Permission("nexus.dev.test"),
    aliases = listOf(""),
    playerOnly = true,
    usage = CommandUsage(
        label = "test",
        arguments = listOf()
    )
) {
    override fun execute(user: User, args: CommandArguments): CommandResult {
        user.sendMessage(hasPrefix = true) {
            append("<green>Your skin URL is: <white>${if (user.data.skin != null) user.data.skin.toString() else "null"}")
            build()
        }
        return CommandResult.SUCCESS
    }
}