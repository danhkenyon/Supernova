// filepath: e:\database\src\main\kotlin\net\minepact\examples\permission\repositories\PermissionStateRepository.kt
package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.Player
import net.minepact.supernova.api.database.example.state.PermissionState

object PermissionStateRepository : Repository<PermissionState>() {
    fun getByPlayer(player: Player): List<PermissionState> = select("userId", player.uuid).join()
}

