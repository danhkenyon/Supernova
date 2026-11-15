package net.minepact.supernova.api.minecraft.player.location.world

import net.minepact.supernova.api.minecraft.player.location.world.config.WorldConfigManager
import net.minepact.supernova.api.minecraft.player.location.world.generator.WorldGeneratorRegistry
import org.bukkit.Bukkit
import org.bukkit.WorldCreator
import java.nio.file.Files

object WorldManager {
    fun initialise() {
        WorldConfigManager.loadAll().forEach { world ->
            WorldRegistry.register(world)
        }

        Bukkit.getWorlds().forEach { bukkitWorld ->
            val world = WorldRegistry.register(bukkitWorld)
            if (world.managed) world.applyData()
        }
    }

    fun create(name: String, data: WorldData = WorldData()): World? {
        check(Bukkit.isPrimaryThread()) { "World creation must be performed on the main thread." }
        require(name.isNotBlank()) { "World name cannot be empty." }
        require(name.matches(Regex("[a-zA-Z0-9._-]+")) && name != "." && name != "..") { "Invalid world name." }
        require(!WorldRegistry.contains(name)) { "A world named '$name' is already registered." }
        require(Bukkit.getWorld(name) == null) { "A Bukkit world named '$name' already exists." }

        val creator = WorldCreator(name)
            .environment(data.environment)
            .type(data.type)
            .seed(data.seed)
            .generateStructures(data.generateStructures)

        data.generator?.let { id ->
            val generator = WorldGeneratorRegistry.get(id)
                ?: throw IllegalArgumentException("Unknown world generator '$id'.")

            creator.generator(generator)
        }

        val bukkitWorld = Bukkit.createWorld(creator) ?: return null
        val world = WorldRegistry.get(bukkitWorld.uid)
            ?: WorldRegistry.register(bukkitWorld)

        world.data = data
        world.managed = true

        world.applyData()
        WorldConfigManager.create(world)

        return world
    }

    fun load(world: World): World? {
        check(Bukkit.isPrimaryThread()) { "World loading must be performed on the main thread." }

        if (world.isLoaded()) return world
        val creator = WorldCreator(world.name)
            .environment(world.data.environment)
            .type(world.data.type)
            .seed(world.data.seed)
            .generateStructures(world.data.generateStructures)

        world.data.generator?.let { id ->
            val generator = WorldGeneratorRegistry.get(id)
                ?: throw IllegalArgumentException("Unknown world generator '$id'.")

            creator.generator(generator)
        }

        val bukkitWorld = Bukkit.createWorld(creator) ?: return null

        require(bukkitWorld.uid == world.uuid) { "Loaded world UUID does not match its saved configuration." }

        val registered = WorldRegistry.get(bukkitWorld.uid)
            ?: WorldRegistry.register(world)
        registered.applyData()

        return registered
    }

    fun unload(world: World, save: Boolean = true): Boolean {
        check(Bukkit.isPrimaryThread()) { "World unloading must be performed on the main thread." }

        val bukkitWorld = world.asBukkitWorld() ?: return false

        require(bukkitWorld != Bukkit.getWorlds().firstOrNull()) { "Cannot unload the primary world." }
        require(bukkitWorld.players.isEmpty()) { "Cannot unload a world containing players." }

        return Bukkit.unloadWorld(bukkitWorld, save)
    }

    fun delete(world: World): Boolean {
        check(Bukkit.isPrimaryThread()) { "World deletion must be initiated on the main thread." }

        val bukkitWorld = world.asBukkitWorld()

        require(
            bukkitWorld == null || bukkitWorld != Bukkit.getWorlds().firstOrNull()
        ) { "Cannot delete the primary world." }
        require(bukkitWorld == null || bukkitWorld.players.isEmpty()) { "Cannot delete a world containing players." }

        if (bukkitWorld != null && !Bukkit.unloadWorld(bukkitWorld, false)) return false

        val container = Bukkit.getWorldContainer().toPath().toAbsolutePath().normalize()
        val directory = container.resolve(world.name).normalize()

        require(directory.parent == container) { "Invalid world directory." }

        if (!Files.exists(directory)) {
            WorldConfigManager.delete(world)
            WorldRegistry.unregister(world)
            return false
        }

        Files.walk(directory).use { paths ->
            paths.sorted(Comparator.reverseOrder())
                .forEach { path -> Files.delete(path) }
        }

        WorldRegistry.unregister(world)

        return true
    }

    fun load(name: String): World? {
        val world = WorldRegistry.get(name) ?: return null
        return load(world)
    }

    fun unload(name: String, save: Boolean = true): Boolean {
        val world = WorldRegistry.get(name) ?: return false
        return unload(world, save)
    }

    fun delete(name: String): Boolean {
        val world = WorldRegistry.get(name) ?: return false
        return delete(world)
    }

    fun adopt(world: World): World {
        val registered = WorldRegistry.get(world.uuid)
            ?: throw IllegalArgumentException("World is not registered.")

        registered.managed = true
        return registered
    }

    fun isManaged(world: World): Boolean = world.managed
}