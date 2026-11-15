package net.minepact.supernova.api.minecraft.player.location.world

import org.bukkit.Difficulty
import org.bukkit.World.Environment
import org.bukkit.WorldType

data class WorldData(
    val environment: Environment = Environment.NORMAL, // Dimension
    val type: WorldType = WorldType.NORMAL, // Generation Type

    val seed: Long = 0L,
    val generateStructures: Boolean = true,
    val generator: String? = null, // id of custom generator

    val difficulty: Difficulty = Difficulty.NORMAL,

    val pvp: Boolean = true,
    val allowMonsters: Boolean = true,
    val allowAnimals: Boolean = true,

    val autoSave: Boolean = true
)