package net.minepact.supernova.api.scoreboard

import org.bukkit.entity.Player
import org.bukkit.scoreboard.Scoreboard as BukkitScoreboard

object ScoreboardRegistry {
    private val scoreboards: MutableMap<String, Scoreboard> = mutableMapOf()

    fun reload() {
        scoreboards.clear()

        findScoreboards().forEach { register(it.first, it.second) }
    }

    fun register(id: String, scoreboard: Scoreboard) {
        if (scoreboards[id] != null) throw IllegalStateException("Duplicate scoreboard entry. id = $id")
        scoreboards[id] = scoreboard
    }

    fun unregister(id: String) {
        scoreboards.remove(id)
    }

    fun map(): Map<String, Scoreboard> = scoreboards.toMap()
    fun all(): List<Scoreboard> = scoreboards.values.toList()

    fun allIDs(): List<String> = scoreboards.keys.toList()

    fun get(id: String): Scoreboard? {
        return scoreboards[id]
    }

    fun getBukkit(id: String, player: Player): BukkitScoreboard? {
        return scoreboards[id]?.asBukkitScoreboard(player)
    }
}