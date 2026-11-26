package net.minepact.supernova.api.player

import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import net.kyori.adventure.title.Title
import net.minecraft.server.level.ServerPlayer
import net.minepact.supernova.Main
import net.minepact.supernova.api.config.ConfigFile
import net.minepact.supernova.api.config.ConfigType
import net.minepact.supernova.api.logger.LogType
import net.minepact.supernova.api.logger.Logger
import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.MessageBuilder
import net.minepact.supernova.api.message.MessageTarget
import net.minepact.supernova.api.message.helpers.Messages.NEXUS_PREFIX
import net.minepact.supernova.api.message.render.MessageRenderers
import net.minepact.supernova.api.scoreboard.ScoreboardRegistry
import org.apache.commons.io.output.ByteArrayOutputStream
import org.bukkit.Bukkit
import org.bukkit.GameMode
import org.bukkit.command.CommandSender
import org.bukkit.craftbukkit.entity.CraftPlayer
import org.bukkit.entity.Player
import java.io.DataOutputStream
import java.time.Duration
import java.util.*
import net.minecraft.world.entity.player.Player as MinecraftPlayer
import org.bukkit.entity.Player as BukkitPlayer

@Suppress("UNUSED")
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

    /* CASTING */

    fun asBukkitPlayer(): BukkitPlayer? = Bukkit.getPlayer(uuid)
    fun asCommandSender(): CommandSender? = asBukkitPlayer() as? CommandSender
    fun asCraftBukkitPlayer(): CraftPlayer? = asBukkitPlayer() as? CraftPlayer
    fun asMinecraftPlayer(): MinecraftPlayer? = asCraftBukkitPlayer()?.handle
    fun asServerPlayer(): ServerPlayer? = asCraftBukkitPlayer()?.handle

    /* MESSAGE HELPERS */

    private fun buildMessage(
        hasPrefix: Boolean = false,
        prefix: MessageBuilder = NEXUS_PREFIX,
        builder: MessageBuilder.() -> Unit
    ): Message {
        return MessageBuilder().apply {
            if (hasPrefix) append(prefix.build())
            builder()
        }.build()
    }

    private fun render(target: MessageTarget, message: Message): Component {
        return MessageRenderers.render(target, message)
    }

    /* CHAT MESSAGES */

    fun sendMessage(message: Message) {
        asBukkitPlayer()?.sendMessage(render(MessageTarget.CHAT, message))
    }

    fun sendMessage(vararg messages: Message) {
        messages.forEach(::sendMessage)
    }

    fun sendMessage(message: String) {
        sendMessage(MessageBuilder().append(message).build())
    }

    fun sendMessage(vararg messages: String) {
        messages.forEach(::sendMessage)
    }

    fun sendMessage(builder: MessageBuilder.() -> Unit) {
        sendMessage(MessageBuilder().apply(builder).build())
    }

    fun sendMessage(
        hasPrefix: Boolean = false,
        prefix: MessageBuilder = NEXUS_PREFIX,
        builder: MessageBuilder.() -> Unit
    ) {
        sendMessage(buildMessage(hasPrefix, prefix, builder))
    }

    /* ACTION BAR MESSAGES */

    fun sendActionBar(message: Message) {
        asBukkitPlayer()?.sendActionBar(render(MessageTarget.ACTION_BAR, message))
    }

    fun sendActionBar(message: String) {
        sendActionBar(MessageBuilder().append(message).build())
    }

    fun sendActionBar(builder: MessageBuilder.() -> Unit) {
        sendActionBar(MessageBuilder().apply(builder).build())
    }

    fun sendActionBar(
        hasPrefix: Boolean = false,
        prefix: MessageBuilder = NEXUS_PREFIX,
        builder: MessageBuilder.() -> Unit
    ) {
        sendActionBar(buildMessage(hasPrefix, prefix, builder))
    }

    /* TITLE MESSAGES */

    fun sendTitle(
        title: Message,
        subtitle: Message = MessageBuilder().build(),
        fadeIn: Duration = Duration.ofMillis(500),
        stay: Duration = Duration.ofSeconds(3),
        fadeOut: Duration = Duration.ofMillis(500)
    ) {
        val player = asBukkitPlayer() ?: return
        player.showTitle(
            Title.title(
                render(MessageTarget.TITLE, title),
                render(MessageTarget.SUBTITLE, subtitle),
                Title.Times.times(fadeIn, stay, fadeOut)
            )
        )
    }

    fun sendTitle(
        title: String,
        subtitle: String = "",
        fadeIn: Duration = Duration.ofMillis(500),
        stay: Duration = Duration.ofSeconds(3),
        fadeOut: Duration = Duration.ofMillis(500)
    ) {
        sendTitle(
            MessageBuilder().append(title).build(),
            MessageBuilder().append(subtitle).build(),
            fadeIn,
            stay,
            fadeOut
        )
    }

    fun sendTitle(
        title: MessageBuilder.() -> Unit,
        subtitle: MessageBuilder.() -> Unit = {},
        fadeIn: Duration = Duration.ofMillis(500),
        stay: Duration = Duration.ofSeconds(3),
        fadeOut: Duration = Duration.ofMillis(500)
    ) {
        sendTitle(
            MessageBuilder().apply(title).build(),
            MessageBuilder().apply(subtitle).build(),
            fadeIn,
            stay,
            fadeOut
        )
    }

    fun clearTitle() {
        asBukkitPlayer()?.clearTitle()
    }

    /* BOSS BAR MESSAGES */

    private val bossBars: MutableSet<BossBar> = mutableSetOf()

    fun showBossBar(
        message: Message,
        progress: Float = 1.0f,
        color: BossBar.Color = BossBar.Color.PURPLE,
        overlay: BossBar.Overlay = BossBar.Overlay.PROGRESS
    ): BossBar? {
        val player = asBukkitPlayer() ?: return null

        require(progress in 0.0f..1.0f) { "Boss bar progress must be between 0.0 and 1.0." }
        val bossBar = BossBar.bossBar(
            render(MessageTarget.ACTION_BAR, message),
            progress,
            color,
            overlay
        )

        bossBars.add(bossBar)
        player.showBossBar(bossBar)

        return bossBar
    }

    fun showBossBar(
        message: String,
        progress: Float = 1.0f,
        color: BossBar.Color = BossBar.Color.PURPLE,
        overlay: BossBar.Overlay = BossBar.Overlay.PROGRESS
    ): BossBar? {
        return showBossBar(
            MessageBuilder().append(message).build(),
            progress,
            color,
            overlay
        )
    }

    fun updateBossBar(
        bossBar: BossBar,
        message: Message? = null,
        progress: Float? = null,
        color: BossBar.Color? = null,
        overlay: BossBar.Overlay? = null
    ) {
        message?.let { bossBar.name(render(MessageTarget.ACTION_BAR, it)) }
        progress?.let {
            require(it in 0.0f..1.0f)
            bossBar.progress(it)
        }

        color?.let(bossBar::color)
        overlay?.let(bossBar::overlay)
    }

    fun hideBossBar(bossBar: BossBar) {
        asBukkitPlayer()?.hideBossBar(bossBar)
        bossBars.remove(bossBar)
    }

    fun hideBossBars() {
        val player = asBukkitPlayer() ?: return

        bossBars.toList().forEach(player::hideBossBar)
        bossBars.clear()
    }

    /* OTHER */

    fun getActiveScoreboardID(): String? = ScoreboardRegistry.map()
        .filter { (_, scoreboard) -> scoreboard.condition?.let { it(this) } == true }
        .maxByOrNull { (_, scoreboard) -> scoreboard.weight }
        ?.key

    fun updateScoreboard() {
        val player: Player = this.asBukkitPlayer() ?: return
        val scoreboardId = this.getActiveScoreboardID()

        if (scoreboardId == null) {
            player.scoreboard = Bukkit.getScoreboardManager().newScoreboard
            return
        }

        val bukkitScoreboard = ScoreboardRegistry.getBukkit(scoreboardId, player) ?: return

        player.scoreboard = bukkitScoreboard
        return
    }

    fun transferServer(serverName: String) {
        val player = this.asBukkitPlayer() ?: return

        val output = ByteArrayOutputStream()
        val data = DataOutputStream(output)

        data.writeUTF("Connect")
        data.writeUTF(serverName)

        this.sendMessage {
            append("<yellow>Sending you to <white>$serverName</white>...")
            build()
        }

        player.sendPluginMessage(Main.instance, "BungeeCord", output.toByteArray())

    }

    fun getGameMode(): GameMode = this.asBukkitPlayer()!!.gameMode
    fun setGameMode(mode: GameMode) {
        this.asBukkitPlayer()!!.gameMode = mode
    }

    /* SUDO */

    fun force(type: ForceType, string: String, amount: Int = 1) {
        if (!data.online) {
            Logger.log("Attempted to sudo an offline player.", LogType.ERROR)
            return
        }

        require(amount > 0) { "Number of commands cannot be 0." }

        when (type) {
            ForceType.COMMAND -> forceCommand(string, amount)
            ForceType.CHAT -> forceChat(string, amount)
        }
    }

    private fun forceCommand(command: String, amount: Int) {
        val player: BukkitPlayer = this.asBukkitPlayer() ?: return

        repeat(amount) {
            val success = player.performCommand(command.removePrefix("/"))
            if (!success) Logger.log("Failed to execute command /$command for $username")
        }

        Logger.log("Forced $username to run /$command [$amount time(s)]")
    }

    private fun forceChat(chat: String, amount: Int) {
        val player: BukkitPlayer = this.asBukkitPlayer() ?: return
        for (i in 1..amount) player.chat(chat)

        Logger.log("Forced $username to say $chat [$amount time(s)]")
    }

    enum class ForceType {
        COMMAND,
        CHAT;
    }
}