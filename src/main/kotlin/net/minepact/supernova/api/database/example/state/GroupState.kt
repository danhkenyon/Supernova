package net.minepact.supernova.api.database.example.state

import net.minepact.supernova.api.database.annotations.ForeignKey
import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import java.util.UUID

@Repository("group_states")
data class GroupState(
    @PrimaryKey @ForeignKey(table = "players", column = "uuid", cascade = true)
    var userId: UUID = UUID.randomUUID(),
    @PrimaryKey @ForeignKey(table = "groups", column = "uuid", cascade = true)
    val groupId: UUID,
    @PrimaryKey @ForeignKey(table = "servers", column = "uuid", cascade = true)
    val serverId: UUID
)