package net.minepact.supernova.api.minecraft.player

import net.minecraft.server.level.ServerPlayer
import net.minepact.supernova.api.config.ConfigFile
import net.minepact.supernova.api.config.ConfigType
import net.minepact.supernova.api.logger.LogType
import net.minepact.supernova.api.logger.Logger
import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.MessageBuilder
import net.minepact.supernova.api.message.helpers.Messages.NEXUS_PREFIX
import net.minepact.supernova.api.message.render.MessageRenderer
import net.minepact.supernova.api.message.sendMessage
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.craftbukkit.entity.CraftPlayer
import java.util.*
import net.minecraft.world.entity.player.Player as MinecraftPlayer
import org.bukkit.entity.Player as BukkitPlayer

class User(
    val uuid: UUID,
    val username: String,
    val data: UserData
) {
    private var dataFile: ConfigFile = ConfigFile("${uuid}_data", "user_data/${uuid}.yml", ConfigType.YAML)
    private var logFile: ConfigFile = ConfigFile("${uuid}_log", "user_log/${uuid}.txt", ConfigType.PLAIN_TEXT)

    companion object {
        val CONSOLE_USER: User = User(
            uuid = UUID(0, 0),
            username = "Console",
            data = UserData()
        )
    }

    fun asBukkitPlayer(): BukkitPlayer? = Bukkit.getPlayer(uuid)
    fun asCommandSender(): CommandSender? = asBukkitPlayer() as? CommandSender
    fun asCraftBukkitPlayer(): CraftPlayer? = asBukkitPlayer() as? CraftPlayer
    fun asMinecraftPlayer(): MinecraftPlayer? = asCraftBukkitPlayer()?.handle
    fun asServerPlayer(): ServerPlayer? = asCraftBukkitPlayer()?.handle

    fun sendMessage(message: Message) {
        this.asBukkitPlayer()?.sendMessage(message)
    }
    fun sendMessage(vararg messages: Message) {
        for (message in messages) sendMessage(message)
    }

    fun sendMessage(message: String) {
        sendMessage(MessageBuilder().append(message).build())
    }
    fun sendMessage(vararg messages: String) {
        for (message in messages) sendMessage(message)
    }

    fun sendMessage(builder: MessageBuilder.() -> Unit) {
        val message = MessageBuilder().apply(builder).build()
        sendMessage(message)
    }

    fun sendMessage(
        hasPrefix: Boolean = false,
        prefix: MessageBuilder = NEXUS_PREFIX,
        builder: MessageBuilder.() -> Unit
    ) {
        val message = MessageBuilder()
        if (hasPrefix) {
            message.append(prefix.build())
        }
        message.apply(builder).build()

        MessageRenderer<>
    }

    fun inventory() {}

    fun teleport() {}

    fun kick() {}
    fun warn() {}
    fun mute() {}
    fun ban() {}
    fun ipBan() {}

    fun log() {}

    fun force(type: ForceType, string: String, amount: Int = 1) {
        when (type) {
            ForceType.COMMAND -> forceCommand(string, amount)
            ForceType.CHAT -> forceChat(string, amount)
        }
    }

    private fun forceCommand(command: String, amount: Int) {
        if (!data.online) {
            Logger.log("Attempted to sudo an offline player.", LogType.ERROR)
            return
        }

        require(amount > 0) { "Number of commands cannot be 0." }

        val player: BukkitPlayer = this.asBukkitPlayer() ?: return
        for (i in 1..amount) player.performCommand(command)
    }

    private fun forceChat(chat: String, amount: Int) {
        if (!data.online) {
            Logger.log("Attempted to sudo an offline player.", LogType.ERROR)
            return
        }

        require(amount > 0) { "Number of chats cannot be 0." }

        val player: BukkitPlayer = this.asBukkitPlayer() ?: return
        for (i in 1..amount) player.chat(chat)
    }

    enum class ForceType {
        COMMAND,
        CHAT;
    }
}