package net.minepact.supernova.api.world.generator

import org.bukkit.generator.ChunkGenerator

fun interface WorldGenerator {
    fun create(): ChunkGenerator
}