package net.minepact.supernova.api.config

import net.minepact.supernova.api.config.parser.*
import kotlin.reflect.KClass

enum class ConfigType(val parser: KClass<out ConfigParser>) {
    YAML(YamlParser::class),
    JSON(JsonParser::class),
    NEXUS(NexusParser::class),
    PLAIN_TEXT(PlainTextParser::class);
}