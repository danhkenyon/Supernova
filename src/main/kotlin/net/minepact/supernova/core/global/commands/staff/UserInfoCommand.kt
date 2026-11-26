package net.minepact.supernova.core.global.commands.staff

import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.commands.arguments.ExpectedArgument
import net.minepact.supernova.api.commands.arguments.Provider
import net.minepact.supernova.api.commands.arguments.types.composite.UserArgumentType
import net.minepact.supernova.api.message.action.Action
import net.minepact.supernova.api.permissions.Permission
import net.minepact.supernova.api.player.User

class UserInfoCommand : Command(
    name = "user-info",
    description = "Provides a user's data to the sender.",
    permission = Permission("nexus.admin.info"),
    aliases = listOf("userinfo", "user", "info"),
    usage = CommandUsage(
        label = "user-info",
        arguments = listOf<ExpectedArgument<*>>(
            ExpectedArgument(
                name = "user",
                type = UserArgumentType,
                optional = true,
                contextualProvider = { context -> Provider.USERS(context.sender) }
            )
        )
    )
) {
    override fun execute(user: User, args: CommandArguments): CommandResult {
        val target: User = args.getOrNull("user") ?: user

        val skinUrl: String = if (target.data.skin == null) "null" else target.data.skin.toString()

        user.sendMessage(hasPrefix = true) {
            append("<green>${target.username}'s Information: </green><white><underlined>Hover!</underlined></white>\n") {
                action(
                    Action.SHOW_TEXT,
                    "<yellow>UUID: <white>${target.uuid}</white>\n" +
                            "<yellow>Username: <white>${target.username}</white>\n" +
                            "<yellow>Nickname: <white>${target.data.nickname}</white>\n" +
                            "<yellow>Skin URL: <white>${skinUrl.substring(0..37)}</white>\n" +
                            "<yellow>Last Seen: ${if (target.data.online) "<green>Now" else /* Format Time */ "<red>${System.currentTimeMillis() - user.data.lastOnline}"}\n" +
                            "<yellow>Online: ${if (target.data.online) "<green>True" else "<red>False"}\n" +
                            "<yellow>Vanished: ${if (target.data.vanished) "<green>True" else "<red>False"}\n" +
                            "<yellow>Synced: ${if (target.data.synced) "<green>True" else "<red>False"}\n" +
                            (if (target.data.synced) "<yellow>Discord ID: <white>${user.data.discordId}</white>\n" else "") +
                            "<yellow>Recent IPs: \n${user.data.ipHistory.map { "    <gray>- <white>${it}" }}"
                )
                action(
                    Action.COPY_TO_CLIPBOARD,
                    "UUID: ${target.uuid}\n" +
                            "Username: ${target.username}\n" +
                            "Nickname: ${target.data.nickname}\n" +
                            "Skin URL: ${skinUrl}<\n" +
                            "Last Seen: ${if (target.data.online) "Now" else /* Format Time */ "${System.currentTimeMillis() - user.data.lastOnline}"}\n" +
                            "Online: ${if (target.data.online) "True" else "False"}\n" +
                            "Vanished: ${if (target.data.vanished) "True" else "False"}\n" +
                            "Synced: ${if (target.data.synced) "True" else "False"}\n" +
                            (if (target.data.synced) "Discord ID: <white>${user.data.discordId}\n" else "") +
                            "Recent IPs: \n${user.data.ipHistory.map { "    - $it" }}\n"
                )
            }
            build()
        }

        return CommandResult.SUCCESS
    }
}