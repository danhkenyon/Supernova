package net.minepact.supernova.core.global.commands

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.commands.arguments.ExpectedArgument
import net.minepact.supernova.api.commands.arguments.types.primative.StringArgumentType
import net.minepact.supernova.api.message.colour.MessageColour
import net.minepact.supernova.api.message.parser.MessageParser
import net.minepact.supernova.api.player.User

class ChatColourCommand : Command(
    name = "chat-colour",
    description = "Allows for changes to be made to the sever's scoreboard.",
    aliases = listOf("chatc", "chat-color"),
    playerOnly = false,
    cooldown = 1.0,
    usage = CommandUsage(
        label = "chat-colour",
        arguments = listOf(
            ExpectedArgument(
                name = "colour",
                type = StringArgumentType,
                optional = false,
                potentialValues = MessageParser.NAMED_COLORS.keys.toList(),
            )
        )
    )
) {
    override fun execute(
        user: User,
        args: CommandArguments
    ): CommandResult {
        val colour: String = args.get("colour")
        user.data.chatColour = MessageParser.NAMED_COLORS[colour] ?: MessageColour.WHITE

        return CommandResult.SUCCESS
    }

}