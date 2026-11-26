package net.minepact.supernova.api.scoreboard

import net.kyori.adventure.text.Component
import net.minepact.supernova.api.message.Message
import net.minepact.supernova.api.message.MessageTarget
import net.minepact.supernova.api.message.render.MessageRenderers
import net.minepact.supernova.api.player.User
import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.entity.Player
import org.bukkit.scoreboard.Criteria
import org.bukkit.scoreboard.DisplaySlot
import org.bukkit.scoreboard.Scoreboard as BukkitScoreboard

data class Scoreboard(
    var title: Message? = null,
    var weight: Int = 0,
    var lines: List<ScoreboardLine>? = null,
    var condition: ((User) -> Boolean)? = null
) {
    fun asBukkitScoreboard(player: Player): BukkitScoreboard {
        val bukkitScoreboard = Bukkit.getScoreboardManager().newScoreboard

        val objective = bukkitScoreboard.registerNewObjective(
            "test",
            Criteria.DUMMY,
            MessageRenderers.render<Component>(
                MessageTarget.SCOREBOARD_TITLE,
                title!!,
                player
            )
        )

        objective.displaySlot = DisplaySlot.SIDEBAR

        lines?.forEachIndexed { index, line ->
            val team = bukkitScoreboard.registerNewTeam("line_$index")
            val entry = ChatColor.entries[index].toString()

            team.addEntry(entry)

            val rendered = MessageRenderers.render<Component>(
                MessageTarget.SCOREBOARD_LINE,
                line.text,
                player
            )

            team.prefix(rendered)

            objective.getScore(entry).score = lines!!.size - index
        }

        return bukkitScoreboard
    }
}