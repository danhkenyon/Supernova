package net.minepact.supernova.core.global.runnables

import net.minepact.supernova.Main
import net.minepact.supernova.api.player.VanishManager
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

class VanishRunnable : BukkitRunnable() {

    override fun run() {
        val users = VanishManager.all()

        for (viewer in Bukkit.getOnlinePlayers()) {
            for ((uuid, user) in users) {
                user.sendActionBar {
                    append("<green>You are vanished.</green>")
                    build()
                }

                if (viewer.uniqueId == uuid) continue
                val bukkitPlayer: Player = user.asBukkitPlayer() ?: continue

                if (viewer.hasPermission("nexus.vanish.see")) viewer.showPlayer(Main.instance, bukkitPlayer)
                else viewer.hidePlayer(Main.instance, bukkitPlayer)
            }
        }
    }
}