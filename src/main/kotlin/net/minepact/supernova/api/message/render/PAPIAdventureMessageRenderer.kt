package net.minepact.supernova.api.message.render

import net.kyori.adventure.text.Component
import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.adapter.PAPIAdventureAdapter
import org.bukkit.entity.Player

class PAPIAdventureMessageRenderer : MessageRenderer<Component> {

    override fun render(message: Message, player: Player?): Component {
        return PAPIAdventureAdapter.convert(message, player)
    }
}