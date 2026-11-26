package net.minepact.supernova.core.global.commands.gamemode

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.commands.arguments.ExpectedArgument
import net.minepact.supernova.api.commands.arguments.Provider
import net.minepact.supernova.api.commands.arguments.types.composite.UserArgumentType
import net.minepact.supernova.api.commands.arguments.types.primative.StringArgumentType
import net.minepact.supernova.api.message.helpers.Messages.ERROR_PREFIX
import net.minepact.supernova.api.permissions.Permission
import net.minepact.supernova.api.player.User
import org.bukkit.GameMode

class GameModeCommand : Command(
    name = "gamemode",
    description = "Changes the player's gamemode to the chosen type.",
    permission = Permission("nexus.gamemode"),
    aliases = listOf("game-mode", "gm"),
    playerOnly = true,
    usage = CommandUsage(
        label = "creative", arguments = listOf(
            ExpectedArgument(
            name = "game-mode",
            type = StringArgumentType,
            optional = false,
            contextualProvider = { context -> Provider.GAME_MODES(context.sender) }
        ),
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
        val target = args.getOrNull("player") ?: user
        var mode: GameMode
        try {
            mode = GameMode.valueOf(args.get<String>("game-mode").uppercase())
        } catch (_: Exception) {
            target.sendMessage(hasPrefix = true, prefix = ERROR_PREFIX) {
                append("<red>That is not a valid mode.")
                build()
            }
            return CommandResult.FAILURE
        }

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