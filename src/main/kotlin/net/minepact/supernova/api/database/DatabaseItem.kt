package net.minepact.supernova.api.database

import net.minepact.supernova.api.database.json.JsonSerializer
import net.minepact.supernova.api.database.json.JsonUtil

open class DatabaseItem {
    override fun toString(): String = JsonSerializer.toJson(this)

    companion object {
        inline fun <reified T : DatabaseItem> fromString(json: String?): T? = JsonUtil.fromJson<T>(json)
    }
}