// filepath: e:\database\src\main\kotlin\net\minepact\examples\permission\repositories\GroupPermissionStateRepository.kt
package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.state.GroupPermissionState
import java.util.UUID

object GroupPermissionStateRepository : Repository<GroupPermissionState>() {
    fun getByGroup(groupId: UUID): List<GroupPermissionState> = select("groupId", groupId).join()
}

