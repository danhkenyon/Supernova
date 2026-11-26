package net.minepact.supernova.api.scoreboard

import net.minepact.supernova.Main
import net.minepact.supernova.api.config.ConfigFile
import net.minepact.supernova.api.config.ConfigType
import net.minepact.supernova.api.message.MessageBuilder
import net.minepact.supernova.api.player.User
import java.io.File

private val directory = File("plugins/Supernova/scoreboards")

fun findScoreboards(): List<Pair<String, Scoreboard>> {
    if (!directory.exists()) directory.mkdirs()

    val defaultFile = File(directory, "example.yml")
    if (!defaultFile.exists()) {
        defaultFile.writeText(
            """
            scoreboard-id:
              title: "Hello"
              weight: 0
              conditions:
                permission: null
                world: null
                server: null
              lines:
                - "Line 1"
                - "Line 2"
                - "Line 3"
            """.trimIndent()
        )
    }

    val scoreboards = mutableListOf<Pair<String, Scoreboard>>()

    directory.listFiles()
        ?.filter { it.isFile && it.extension.equals("yml", true) }
        ?.forEach { file ->
            try {
                val config = ConfigFile(
                    name = "scoreboard_${file.nameWithoutExtension}",
                    path = file.absolutePath,
                    configType = ConfigType.YAML
                )

                val values = config.getConfigValues()
                val ids = values
                    .map { it.key.substringBefore(".") }
                    .distinct()

                ids.forEach { id ->
                    try {
                        fun get(key: String) = values.firstOrNull { it.key == "$id.$key" }?.value

                        val title = get("title") as? String
                            ?: throw IllegalArgumentException("Scoreboard file is missing a title.")
                        val weight = (get("weight") as? Number)?.toInt() ?: 0

                        val permission = get("conditions.permission") as? String
                        val world = get("conditions.world") as? String
                        val server = get("conditions.server") as? String

                        val condition: (User) -> Boolean = { user ->
                            (permission == null || user.asBukkitPlayer()!!.hasPermission(permission)) &&
                                    (world == null || user.asBukkitPlayer()!!.world.name == world) &&
                                    (server == null || Main.serverInfo.name == server)
                        }

                        val lines =
                            get("lines") as? List<*> ?: throw IllegalArgumentException("Scoreboard file missing lines.")
                        val scoreboard = Scoreboard(
                            title = MessageBuilder().append(title).build(),
                            weight = weight,
                            lines = lines.map {
                                ScoreboardLine(
                                    lines.indexOf(it),
                                    MessageBuilder().append(it.toString()).build()
                                )
                            },
                            condition = condition
                        )

                        scoreboards.add(id to scoreboard)

                    } catch (ex: Exception) {
                        println("Failed to parse scoreboard '$id' in ${file.name}: ${ex.message}")
                    }
                }
            } catch (ex: Exception) {
                println("Failed to load scoreboards from '${file.name}': ${ex.message}")
                ex.printStackTrace()
            }
        }

    return scoreboards
}