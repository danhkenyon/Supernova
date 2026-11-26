package net.minepact.supernova.api.message.placeholder

import me.clip.placeholderapi.expansion.PlaceholderExpansion
import net.minepact.supernova.Main
import net.minepact.supernova.api.player.UserRegistry
import org.bukkit.entity.Player
import java.util.*

class SupernovaPlaceholderExpansion() : PlaceholderExpansion() {
    override fun getIdentifier(): String = "supernova"
    override fun getAuthor(): String = Main.instance.description.authors.joinToString(", ")
    override fun getVersion(): String = Main.instance.description.version
    override fun persist(): Boolean = true
    override fun canRegister(): Boolean = true

    override fun onPlaceholderRequest(
        player: Player?,
        params: String
    ): String? {
        return PlaceholderRegistry.resolve(params, UserRegistry.get(player?.uniqueId ?: UUID(0, 0)))
    }
}