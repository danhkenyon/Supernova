package net.minepact.supernova.api.database.example.state

import net.minepact.supernova.api.database.annotations.ForeignKey
import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import java.util.UUID

@Repository("permission_states")
data class PermissionState(
    @PrimaryKey @ForeignKey(table = "players", column = "uuid", cascade = true)
    var userId: UUID = UUID.randomUUID(),
    @PrimaryKey @ForeignKey(table = "servers", column = "uuid", cascade = true)
    var serverId: UUID = UUID.randomUUID(),
    @PrimaryKey
    var permission: String,
    var value: Boolean = true
)
