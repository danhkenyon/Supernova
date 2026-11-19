package net.minepact.supernova.core.global.runnables

import net.minepact.supernova.Main
import net.minepact.supernova.api.minecraft.player.VanishManager
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitRunnable

class VanishRunnable : BukkitRunnable() {
    override fun run() {
        for (player in Bukkit.getOnlinePlayers()) {
            if (player.hasPermission("nexus.vanish.see")) continue
            VanishManager.all().forEach { (_, user) ->
                run {
                    val vanishedPlayer: Player = user.asBukkitPlayer()!!
                    player.hidePlayer(Main.instance, vanishedPlayer)
                    vanishedPlayer.sendActionBar { "" }
                }
            }
        }
    }
}