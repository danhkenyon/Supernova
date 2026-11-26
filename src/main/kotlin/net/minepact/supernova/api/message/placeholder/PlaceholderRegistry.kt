package net.minepact.supernova.api.message.placeholder

import net.minepact.supernova.api.player.User
import java.util.concurrent.*

object PlaceholderRegistry {
    private val placeholders = ConcurrentHashMap<String, (User?) -> String>()

    fun register(id: String, resolver: (User?) -> String) {
        placeholders[id.lowercase()] = resolver
    }

    fun unregister(id: String) {
        placeholders.remove(id.lowercase())
    }

    fun get(id: String): ((User?) -> String)? {
        return placeholders[id.lowercase()]
    }

    fun resolve(id: String, player: User?): String? {
        return placeholders[id.lowercase()]?.invoke(player)
    }

    fun all(): Set<String> = placeholders.keys.toSet()
    fun clear() {
        placeholders.clear()
    }
}
