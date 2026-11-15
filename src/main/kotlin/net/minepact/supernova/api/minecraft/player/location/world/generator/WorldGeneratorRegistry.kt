package net.minepact.supernova.api.minecraft.player.location.world.generator

import org.bukkit.generator.ChunkGenerator
import java.util.*

object WorldGeneratorRegistry {
    private val generators: MutableMap<String, WorldGenerator> = mutableMapOf()

    private fun normalise(id: String): String = id.lowercase(Locale.ROOT)

    fun all(): Map<String, WorldGenerator> = generators.toMap()

    fun get(id: String): ChunkGenerator? = generators[normalise(id)]?.create()
    fun contains(id: String): Boolean = generators.containsKey(normalise(id))

    fun register(id: String, generator: WorldGenerator) {
        require(id.isNotBlank()) { "Generator ID cannot be empty." }
        require(id.matches(Regex("[a-zA-Z0-9._-]+"))) { "Invalid generator ID." }
        require(!contains(id)) { "A generator with ID '$id' is already registered." }

        generators[normalise(id)] = generator
    }

    fun unregister(id: String): Boolean = generators.remove(normalise(id)) != null

    fun clear() {
        generators.clear()
    }
}