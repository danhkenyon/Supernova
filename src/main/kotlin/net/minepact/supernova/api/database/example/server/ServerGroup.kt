package net.minepact.supernova.api.database.example.server

import net.minepact.supernova.api.database.annotations.ForeignKey
import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import java.util.UUID

@Repository("server_groups")
data class ServerGroup(
    @PrimaryKey @ForeignKey(table = "groups", column = "uuid", cascade = true)
    var groupId: UUID,
    @PrimaryKey @ForeignKey(table = "servers", column = "uuid", cascade = true)
    var serverId: UUID
)