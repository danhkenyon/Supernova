package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.Player
import net.minepact.supernova.api.database.example.state.GroupState
import java.util.UUID

object GroupStateRepository : Repository<GroupState>() {
    fun getByGroupId(groupId: UUID): List<GroupState> = select("groupId", groupId).join()
    fun getByPlayer(player: Player): List<GroupState> = select("userId", player.uuid).join()
}