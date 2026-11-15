package net.minepact.supernova.api.minecraft.player.location

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.World

data class SpawnData(
    var world: String,
    var x: Double,
    var y: Double,
    var z: Double,
    var yaw: Float,
    var pitch: Float,
) {
    fun asLocation(): Location? {
        val world: World = Bukkit.getWorld(world) ?: return null
        return Location(world, x, y, z, yaw, pitch)
    }
}