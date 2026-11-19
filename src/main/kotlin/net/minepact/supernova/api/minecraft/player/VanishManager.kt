package net.minepact.supernova.api.minecraft.player

import java.util.*

object VanishManager {
    private val VANISHED_USERS: MutableMap<UUID, User> = mutableMapOf()

    fun all() = VANISHED_USERS.toList()

    fun add(user: User) {
        VANISHED_USERS[user.uuid] = user
    }

    fun remove(user: User) {
        VANISHED_USERS.remove(user.uuid)
    }

    fun contains(uuid: UUID) = VANISHED_USERS.containsKey(uuid)
    fun contains(user: User) = VANISHED_USERS.containsKey(user.uuid)
}