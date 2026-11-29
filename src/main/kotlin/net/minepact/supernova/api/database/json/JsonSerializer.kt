package net.minepact.supernova.api.database.json

import java.lang.StringBuilder
import kotlin.reflect.KClass
import kotlin.reflect.full.memberProperties
import kotlin.text.iterator

@Suppress("UNCHECKED_CAST")
object JsonSerializer {
    fun toJson(value: Any?): String {
        if (value == null) return "null"
        return when (value) {
            is String -> escape(value)
            is Number, is Boolean -> value.toString()
            is Map<*, *> -> buildMap(value)
            is Collection<*> -> buildList(value)
            else -> buildObject(value)
        }
    }

    private fun escape(s: String): String {
        val sb = StringBuilder()
        sb.append('"')
        for (c in s) {
            when (c) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(c)
            }
        }
        sb.append('"')
        return sb.toString()
    }
    private fun buildList(col: Collection<*>): String {
        return col.joinToString(prefix = "[", postfix = "]") { toJson(it) }
    }
    private fun buildMap(map: Map<*, *>): String {
        return map.entries.joinToString(prefix = "{", postfix = "}") { (k, v) ->
            val key = if (k is String) escape(k) else toJson(k)
            "$key:${toJson(v)}"
        }
    }
    private fun buildObject(obj: Any): String = (obj::class as KClass<Any>).memberProperties.joinToString(prefix = "{", postfix = "}") { "\"${it.name}\":${toJson(it.get(obj))}" }

    fun parseToString(value: String?): String? {
        return value
    }
}

