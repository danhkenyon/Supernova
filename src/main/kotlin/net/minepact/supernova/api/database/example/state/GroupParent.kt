// filepath: e:\database\src\main\kotlin\net\minepact\examples\permission\state\GroupParent.kt
package net.minepact.supernova.api.database.example.state

import net.minepact.supernova.api.database.annotations.ForeignKey
import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import java.util.UUID

@Repository("group_parents")
data class GroupParent(
    @PrimaryKey @ForeignKey(table = "groups", column = "uuid", cascade = true)
    var groupId: UUID,
    @PrimaryKey @ForeignKey(table = "groups", column = "uuid", cascade = true)
    var parentGroupId: UUID
)

