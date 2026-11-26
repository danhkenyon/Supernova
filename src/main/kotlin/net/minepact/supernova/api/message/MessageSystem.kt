package net.minepact.supernova.api.message

import net.minepact.supernova.api.message.render.AdventureMessageRenderer
import net.minepact.supernova.api.message.render.MessageRenderers
import net.minepact.supernova.api.message.render.PAPIAdventureMessageRenderer
import net.minepact.supernova.api.message.render.PlainTextRenderer

object MessageSystem {
    private var initialized = false

    fun initialize() {
        if (initialized) return

        MessageRenderers.register(MessageTarget.CHAT, AdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.ITEM_NAME, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.ITEM_LORE, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.MENU_TITLE, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.ACTION_BAR, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.TITLE, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.SUBTITLE, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.SCOREBOARD_TITLE, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.SCOREBOARD_LINE, PAPIAdventureMessageRenderer())
        MessageRenderers.register(MessageTarget.CONSOLE, PlainTextRenderer())

        initialized = true
    }
}