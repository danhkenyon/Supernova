package net.minepact.supernova.core.global.commands.gamemode

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.commands.arguments.ExpectedArgument
import net.minepact.supernova.api.commands.arguments.Provider
import net.minepact.supernova.api.commands.arguments.types.composite.UserArgumentType
import net.minepact.supernova.api.permissions.Permission
import net.minepact.supernova.api.player.User
import org.bukkit.GameMode

class AdventureCommand : Command(
    name = "adventure",
    description = "Changes the player's gamemode to adventure.",
    permission = Permission("nexus.gamemode.adventure"),
    aliases = listOf("gma", "gamemodea"),
    playerOnly = true,
    usage = CommandUsage(
        label = "adventure", arguments = listOf(
            ExpectedArgument(
            name = "player",
            type = UserArgumentType,
            optional = true,
            contextualProvider = { context -> Provider.USERS(context.sender) }
        )
    ))
) {
    override fun execute(
        user: User,
        args: CommandArguments
    ): CommandResult {
        val mode = GameMode.ADVENTURE
        val target = args.getOrNull("player") ?: user

        if (target.getGameMode() == mode) {
            target.sendMessage(hasPrefix = true) {
                append("<red>You are already in <white>${mode.name.lowercase()}</white>.")
                build()
            }
            return CommandResult.SUCCESS
        }

        target.setGameMode(mode)
        target.sendMessage(hasPrefix = true) {
            append("<green>You are now in <white>${mode.name.lowercase()}</white>.")
            build()
        }

        return CommandResult.SUCCESS
    }
}