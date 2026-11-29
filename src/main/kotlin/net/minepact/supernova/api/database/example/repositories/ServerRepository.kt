package net.minepact.supernova.api.database.example.repositories

import net.minepact.supernova.api.database.Repository
import net.minepact.supernova.api.database.example.server.Server

object ServerRepository : Repository<Server>() {
    fun getByUUID(uuid: String): Server = select("uuid", uuid).join().last()
    fun getByName(name: String): Server = select("name", name).join().last()
    fun getByType(type: String): List<Server> = select("type", type).join()
}