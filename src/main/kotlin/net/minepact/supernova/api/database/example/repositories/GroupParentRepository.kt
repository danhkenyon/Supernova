// filepath: e:\database\src\main\kotlin\net\minepact\examples\permission\repositories\GroupParentRepository.kt
package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.state.GroupParent
import java.util.UUID

object GroupParentRepository : Repository<GroupParent>() {
    fun getByGroupId(groupId: UUID): List<GroupParent> = select("groupId", groupId).join()
    fun getParents(groupId: UUID): List<GroupParent> = getByGroupId(groupId)
}
