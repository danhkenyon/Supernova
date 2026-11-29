package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.server.ServerGroup

object ServerGroupRepository : Repository<ServerGroup>() {
    fun getByServerId(serverId: String): List<ServerGroup> = select("serverId", serverId).join()
    fun getByGroupId(groupId: String): List<ServerGroup> = select("groupId", groupId).join()
}