package net.minepact.supernova.api.config.parser

import net.minepact.supernova.api.config.ConfigFile
import net.minepact.supernova.api.config.ConfigValue

class PlainTextParser : ConfigParser {

    override fun parse(configFile: ConfigFile): List<ConfigValue<Any>> {
        return configFile.getFile().readLines().map { line ->
            ConfigValue(
                key = "",
                value = line
            )
        }
    }

    override fun write(configFile: ConfigFile) {
        val file = configFile.getFile()

        file.parentFile?.mkdirs()

        file.writeText(
            configFile.getConfigValues().joinToString("\n") {
                it.value.toString()
            }
        )
    }
}