package net.minepact.supernova.core.global.events

import net.minepact.supernova.api.events.EventListener
import net.minepact.supernova.api.events.Subscribe
import net.minepact.supernova.api.minecraft.player.User
import net.minepact.supernova.api.minecraft.player.UserData
import net.minepact.supernova.api.minecraft.player.UserRegistry
import net.minepact.supernova.api.minecraft.player.getIPv4
import org.bukkit.event.player.PlayerJoinEvent

class PlayerJoinListener : EventListener {

    @Subscribe
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player
        val user = User(
            uuid = player.uniqueId,
            username = player.name,
            data = UserData(
                online = true
            )
        )

        val address: String? = player.getIPv4()
        if (address != null) user.data.ipHistory.add(address)

        user.data.skin = player.playerProfile.textures.skin

        UserRegistry.register(user)
    }
}