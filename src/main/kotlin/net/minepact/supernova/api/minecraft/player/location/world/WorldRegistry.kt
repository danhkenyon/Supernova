package net.minepact.supernova.api.minecraft.player.location.world

import java.util.*
import org.bukkit.World as BukkitWorld

object WorldRegistry {
    private val worlds: MutableMap<UUID, World> = mutableMapOf()
    private val names: MutableMap<String, UUID> = mutableMapOf()

    private fun normalise(name: String): String = name.lowercase(Locale.ROOT)

    fun all(): List<World> = worlds.values.toList()
    fun allNames(): List<String> = names.keys.toList()
    fun managed(): List<World> = worlds.values.filter { it.managed }.toList()
    fun managedNames(): List<String> = worlds.values
        .filter { it.managed }
        .map { it.name }

    fun unmanaged(): List<World> = worlds.values.filter { !it.managed }.toList()
    fun unmanagedNames(): List<String> = worlds.values
        .filter { !it.managed }
        .map { it.name }

    fun get(uuid: UUID): World? = worlds[uuid]
    fun get(name: String): World? {
        val uuid = names[name.lowercase()] ?: return null
        return get(uuid)
    }

    fun contains(uuid: UUID): Boolean = worlds.containsKey(uuid)
    fun contains(name: String): Boolean = names.containsKey(normalise(name))

    fun register(world: World): World {
        require(!contains(world.uuid)) { "A world with UUID '${world.uuid}' is already registered." }
        require(!contains(world.name)) { "A world named '${world.name}' is already registered." }

        worlds[world.uuid] = world
        names[normalise(world.name)] = world.uuid
        return world
    }

    fun register(world: BukkitWorld): World {
        get(world.uid)?.let { return it }

        return register(
            World(
                uuid = world.uid,
                name = world.name,
                data = WorldData(
                    environment = world.environment,
                    seed = world.seed
                ),
                managed = false
            )
        )
    }

    fun unregister(world: World): Boolean {
        if (worlds[world.uuid] != world) return false

        worlds.remove(world.uuid)
        names.remove(world.name.lowercase())

        return true
    }

    fun clear() {
        worlds.clear()
        names.clear()
    }
}