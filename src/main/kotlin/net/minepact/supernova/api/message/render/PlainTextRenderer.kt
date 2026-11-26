package net.minepact.supernova.api.message.render

import net.minepact.supernova.api.message.Message
import org.bukkit.entity.Player

class PlainTextRenderer : MessageRenderer<String> {

    override fun render(message: Message, player: Player?): String {
        return message.plainText()
    }
}