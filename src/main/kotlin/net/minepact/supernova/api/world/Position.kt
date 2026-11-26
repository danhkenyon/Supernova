package net.minepact.supernova.api.world

import org.bukkit.Location as BukkitLocation
import org.bukkit.World as BukkitWorld

open class Position(
    var world: World,
    var x: Double,
    var y: Double,
    var z: Double,
    var yaw: Float,
    var pitch: Float
) {
    fun asBukkitLocation(): BukkitLocation? {
        val bukkitWorld: BukkitWorld = getBukkitWorld() ?: return null
        return BukkitLocation(bukkitWorld, x, y, z, yaw, pitch)
    }
    fun getBukkitWorld(): BukkitWorld? = world.asBukkitWorld()
}