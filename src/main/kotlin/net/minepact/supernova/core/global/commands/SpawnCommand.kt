package net.minepact.supernova.core.global.commands

import net.minepact.supernova.Main
import net.minepact.supernova.api.commands.Command
import net.minepact.supernova.api.commands.CommandResult
import net.minepact.supernova.api.commands.CommandUsage
import net.minepact.supernova.api.commands.arguments.CommandArguments
import net.minepact.supernova.api.message.helpers.Messages.NEXUS_PREFIX
import net.minepact.supernova.api.message.sendMessage
import net.minepact.supernova.api.minecraft.player.User
import net.minepact.supernova.api.permissions.Permission
import org.bukkit.Bukkit
import org.bukkit.Location

class SpawnCommand : Command(
    name = "spawn",
    description = "",
    permission = Permission("nexus.spawn.teleport"),
    aliases = listOf(""),
    playerOnly = true,
    usage = CommandUsage(label = "spawn",
        arguments = listOf()
    )
) {
    override fun execute(user: User, args: CommandArguments): CommandResult {
        val player = user.asBukkitPlayer() ?: throw IllegalStateException("User is not a BukkitPlayer!")

        player.teleport(Location(
            Bukkit.getWorld(Main.spawnData.world),
            Main.spawnData.x,
            Main.spawnData.y,
            Main.spawnData.z,
            Main.spawnData.yaw,
            Main.spawnData.pitch
        ))

        player.sendMessage(
            NEXUS_PREFIX
                .append("<yellow>Teleporting...")
                .build()
        )

        return CommandResult.SUCCESS
    }
}