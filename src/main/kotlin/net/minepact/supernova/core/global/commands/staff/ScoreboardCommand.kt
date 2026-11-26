package net.minepact.supernova.core.global.commands.staff

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.commands.arguments.ExpectedArgument
import net.minepact.supernova.api.commands.arguments.types.primative.StringArgumentType
import net.minepact.supernova.api.player.User
import net.minepact.supernova.api.scoreboard.ScoreboardRegistry

class ScoreboardCommand : Command(
    name = "scoreboard",
    description = "Allows for changes to be made to the sever's scoreboard.",
    aliases = listOf("sb"),
    playerOnly = false,
    cooldown = 1.0,
    usage = CommandUsage(
        label = "scoreboard",
        arguments = listOf(
            ExpectedArgument(
                name = "action",
                type = StringArgumentType,
                optional = true,
                potentialValues = listOf("reload"),
            )
        )
    )
) {
    override fun execute(
        user: User,
        args: CommandArguments
    ): CommandResult {
        val action: String? = args.getOrNull("action")
        if (action == null) {
            user.sendMessage {
                append("<green>Your current scoreboard is: <white>${user.getActiveScoreboardID()}</white>")
                build()
            }
        } else if (action == "reload") {
            val startTime: Long = System.currentTimeMillis()
            user.sendMessage {
                append("<yellow>Reloading scoreboards...</yellow>")
                build()
            }

            ScoreboardRegistry.reload()
            user.sendMessage {
                append("<green>Reloaded scoreboards.</yellow> <gray><italic>[${System.currentTimeMillis() - startTime}ms]</italic></gray>")
                build()
            }
        }
        return CommandResult.SUCCESS
    }

}