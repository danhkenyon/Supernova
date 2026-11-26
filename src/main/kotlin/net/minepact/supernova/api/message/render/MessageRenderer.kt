package net.minepact.supernova.api.message.render

import net.minepact.supernova.api.message.Message
import org.bukkit.entity.Player

interface MessageRenderer<T : Any> {
    fun render(message: Message, player: Player? = null): T
}