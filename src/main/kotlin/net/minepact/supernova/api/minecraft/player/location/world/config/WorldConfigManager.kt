package net.minepact.supernova.api.minecraft.player.location.world.config

import net.minepact.supernova.api.config.ConfigFile
import net.minepact.supernova.api.config.ConfigType
import net.minepact.supernova.api.config.ConfigValue
import net.minepact.supernova.api.minecraft.player.location.world.World
import net.minepact.supernova.api.minecraft.player.location.world.WorldData
import org.bukkit.Difficulty
import org.bukkit.World.Environment
import org.bukkit.WorldType
import java.io.File
import java.util.*

object WorldConfigManager {
    private val directory = File("plugins/Supernova/worlds")
    private val configs: MutableMap<UUID, ConfigFile> = mutableMapOf()

    fun all(): List<ConfigFile> = configs.values.toList()
    fun get(uuid: UUID): ConfigFile? = configs[uuid]

    fun loadAll(): List<World> {
        directory.mkdirs()

        val worlds = mutableListOf<World>()

        directory.listFiles()
            ?.filter { it.isFile && it.extension.equals("yml", true) }
            ?.forEach { file ->
                try {
                    val config = ConfigFile(
                        name = "world-${file.nameWithoutExtension.lowercase()}",
                        path = file.absolutePath,
                        configType = ConfigType.YAML
                    )

                    val world = deserialize(config)

                    configs[world.uuid] = config
                    worlds.add(world)
                } catch (exception: Exception) {
                    println("Failed to load world configuration '${file.name}': ${exception.message}")
                    exception.printStackTrace()
                }
            }

        return worlds
    }

    fun create(world: World): ConfigFile {
        val config = ConfigFile(
            name = "world-${world.name.lowercase(Locale.ROOT)}",
            path = File(directory, "${world.name}.yml").absolutePath,
            configType = ConfigType.YAML
        )

        configs[world.uuid] = config

        save(world)
        return config
    }

    fun save(world: World) {
        val config = configs[world.uuid] ?: create(world)

        val values = serialize(world)
        for (value in values) config.setValue(value)
    }

    fun delete(world: World): Boolean {
        val config = configs.remove(world.uuid) ?: return false

        config.unload()
        return config.getFile().delete()
    }

    private fun serialize(world: World): List<ConfigValue<Any>> {
        val data = world.data

        return listOf(
            ConfigValue("world.uuid", world.uuid.toString()),
            ConfigValue("world.name", world.name),
            ConfigValue("world.managed", world.managed),

            ConfigValue("world.environment", data.environment.name),
            ConfigValue("world.type", data.type.name),

            ConfigValue("world.seed", data.seed),
            ConfigValue("world.generate-structures", data.generateStructures),
            ConfigValue("world.generator", data.generator ?: "default"),

            ConfigValue("world.difficulty", data.difficulty.name),

            ConfigValue("world.pvp", data.pvp),
            ConfigValue("world.allow-monsters", data.allowMonsters),
            ConfigValue("world.allow-animals", data.allowAnimals),

            ConfigValue("world.auto-save", data.autoSave)
        )
    }

    private fun deserialize(config: ConfigFile): World {
        fun value(key: String): Any? = config.getValue("world.$key")?.value
        fun string(key: String, default: String = ""): String = value(key) as? String ?: default
        fun boolean(key: String, default: Boolean): Boolean = value(key) as? Boolean ?: default
        fun long(key: String, default: Long): Long = (value(key) as? Number)?.toLong() ?: default
        fun <T : Enum<T>> enumValue(key: String, default: T, values: Array<T>): T =
            values.firstOrNull { it.name.equals(string(key, default.name), true) } ?: default

        val uuid = UUID.fromString(string("uuid"))
        val name = string("name")
        val data = WorldData(
            environment = enumValue(
                "environment",
                Environment.NORMAL,
                Environment.entries.toTypedArray()
            ),
            type = enumValue(
                "type",
                WorldType.NORMAL,
                WorldType.entries.toTypedArray()
            ),

            seed = long("seed", 0L),
            generateStructures = boolean("generate-structures", true),
            generator = string("generator", "default").takeUnless { it.equals("default", true) },

            difficulty = enumValue(
                "difficulty",
                Difficulty.NORMAL,
                Difficulty.entries.toTypedArray()
            ),

            pvp = boolean("pvp", true),
            allowMonsters = boolean("allow-monsters", true),
            allowAnimals = boolean("allow-animals", true),

            autoSave = boolean("auto-save", true)
        )

        return World(
            uuid = uuid,
            name = name,
            data = data,
            managed = boolean("managed", true)
        )
    }
}