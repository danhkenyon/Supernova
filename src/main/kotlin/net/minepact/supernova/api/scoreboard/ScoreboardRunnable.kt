package net.minepact.supernova.api.scoreboard

import net.minepact.supernova.api.player.UserRegistry
import org.bukkit.scheduler.BukkitRunnable

class ScoreboardRunnable : BukkitRunnable() {

    override fun run() {
        for (user in UserRegistry.all()) {
            user.updateScoreboard()
        }
    }
}