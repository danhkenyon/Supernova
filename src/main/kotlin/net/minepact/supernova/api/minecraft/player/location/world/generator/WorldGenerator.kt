package net.minepact.supernova.api.minecraft.player.location.world.generator

import org.bukkit.generator.ChunkGenerator

fun interface WorldGenerator {
    fun create(): ChunkGenerator
}