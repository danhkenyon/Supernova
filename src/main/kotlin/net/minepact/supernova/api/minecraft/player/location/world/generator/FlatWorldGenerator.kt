package net.minepact.supernova.api.minecraft.player.location.world.generator

import org.bukkit.Material
import org.bukkit.generator.ChunkGenerator
import org.bukkit.generator.WorldInfo
import java.util.*

class FlatWorldGenerator : ChunkGenerator() {
    override fun shouldGenerateNoise() = false
    override fun shouldGenerateSurface() = false
    override fun shouldGenerateCaves() = false
    override fun shouldGenerateDecorations() = false
    override fun shouldGenerateMobs() = false
    override fun shouldGenerateStructures() = false

    override fun generateNoise(
        worldInfo: WorldInfo,
        random: Random,
        chunkX: Int,
        chunkZ: Int,
        chunkData: ChunkData
    ) {
        val min = chunkData.minHeight

        chunkData.setRegion(
            0, min, 0,
            16, min + 1, 16,
            Material.BEDROCK
        )

        chunkData.setRegion(
            0, min + 1, 0,
            16, min + 4, 16,
            Material.DIRT
        )

        chunkData.setRegion(
            0, min + 4, 0,
            16, min + 5, 16,
            Material.GRASS_BLOCK
        )
    }
}