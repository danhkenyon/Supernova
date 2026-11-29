package net.minepact.supernova.core.global.commands.dev

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.permissions.Permission
import net.minepact.supernova.api.player.User

class DatabaseTestCommand() : Command(
    name = "dev/dbtest",
    description = "Run database integration tests.",
    permission = Permission("nexus.dev.dbtest"),
    aliases = emptyList(),
    usage = CommandUsage(
        label = "dev/dbtest",
        arguments = listOf()
    )
) {
    override fun execute(user: User, args: CommandArguments): CommandResult {

        return CommandResult.SUCCESS
    }
}