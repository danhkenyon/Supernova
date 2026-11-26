package net.minepact.supernova.api.player

import org.bukkit.entity.Player

fun Player.getIPv4(): String? {
    val address = address?.address ?: return null

    return if (address is java.net.Inet4Address) address.hostAddress
    else null
}