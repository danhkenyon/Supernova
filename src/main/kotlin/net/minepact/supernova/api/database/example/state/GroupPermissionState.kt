package net.minepact.supernova.api.database.example.state

import net.minepact.supernova.api.database.annotations.ForeignKey
import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import java.util.UUID

@Repository("group_permission_states")
data class GroupPermissionState(
    @PrimaryKey @ForeignKey(table = "groups", column = "uuid", cascade = true)
    var groupId: UUID = UUID.randomUUID(),
    @PrimaryKey
    var permission: String,
    var value: Boolean = true
)