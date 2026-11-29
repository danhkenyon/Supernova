package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.Player

object PlayerRepository : Repository<Player>() {
    fun getByUUID(uuid: String): Player = select("uuid", uuid).join().last()
    fun getByName(name: String): Player = select("name", name).join().last()

    fun getGroups(player: Player) = GroupStateRepository.getByPlayer(player)
}