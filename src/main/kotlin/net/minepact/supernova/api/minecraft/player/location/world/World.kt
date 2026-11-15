package net.minepact.supernova.api.minecraft.player.location.world

import org.bukkit.Bukkit
import org.bukkit.GameRules
import org.bukkit.Location
import java.util.*
import org.bukkit.World as BukkitWorld

class World(
    val uuid: UUID,
    val name: String,
    data: WorldData,
    managed: Boolean = false
) {
    var data: WorldData = data
        internal set
    var managed: Boolean = managed
        internal set

    fun asBukkitWorld(): BukkitWorld? = Bukkit.getWorld(uuid)
    fun isLoaded(): Boolean = asBukkitWorld() != null
    fun spawnLocation(): Location? = asBukkitWorld()?.spawnLocation
    fun playerCount(): Int = asBukkitWorld()?.players?.size ?: 0

    fun applyData() {
        val world = asBukkitWorld() ?: return

        world.difficulty = data.difficulty
        world.setGameRule<Boolean>(GameRules.PVP, data.pvp)
        world.setAllowMonsterSpawning(data.allowMonsters)
        // add mob spawning
        world.isAutoSave = data.autoSave
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is World) return false

        return uuid == other.uuid
    }

    override fun hashCode(): Int = uuid.hashCode()
}