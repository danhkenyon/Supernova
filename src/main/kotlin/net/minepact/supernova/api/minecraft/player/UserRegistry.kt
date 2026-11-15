package net.minepact.supernova.api.minecraft.player

import java.util.*

object UserRegistry {
    private val users: MutableMap<UUID, User> = mutableMapOf()
    private val uuids: MutableMap<String, UUID> = mutableMapOf()

    fun register(user: User) {
        users[user.uuid] = user
        uuids[user.username] = user.uuid
    }

    fun all(): List<User> = users.values.toList()
    fun uuids(): List<UUID> = uuids.values.toList()

    fun get(uuid: UUID): User? = users[uuid]
    fun get(username: String): User? = users[uuids[username]]
}