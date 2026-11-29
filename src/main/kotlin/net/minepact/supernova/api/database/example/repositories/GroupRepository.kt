package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.Group
import java.util.UUID

object GroupRepository : Repository<Group>() {
    fun getByUUID(uuid: String): Group = select("uuid", uuid).join().last()
    fun getByUUID(uuid: UUID): Group = select("uuid", uuid).join().last()
    fun getByName(name: String): Group = select("name", name).join().last()

    fun getByUUIDs(uuids: Set<UUID>): List<Group> {
        if (uuids.isEmpty()) return emptyList()
        val results = mutableListOf<Group>()
        for (id in uuids) {
            try {
                results.add(select("uuid", id).join().last())
            } catch (_: Exception) {}
        }
        return results
    }
}