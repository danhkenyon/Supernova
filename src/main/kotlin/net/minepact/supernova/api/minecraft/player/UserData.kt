package net.minepact.supernova.api.minecraft.player

import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.colour.MessageColour
import java.net.URL

data class UserData(
    var nickname: Message? = null,
    var chatColour: MessageColour = MessageColour.WHITE,
    var skin: URL? = null,

    var online: Boolean = false,
    var vanished: Boolean = false,

    var lastOnline: Long = 0L,

    var synced: Boolean = false,
    var discordId: Long? = null,

    val ipHistory: MutableList<String> = mutableListOf(),
)