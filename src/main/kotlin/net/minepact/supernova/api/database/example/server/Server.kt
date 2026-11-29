package net.minepact.supernova.api.database.example.server

import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import net.minepact.supernova.api.database.annotations.Unique
import net.minepact.supernova.api.database.example.repositories.ServerRepository
import java.util.UUID

@Repository("servers")
data class Server(
    @PrimaryKey
    var uuid: UUID = UUID.randomUUID(),
    @Unique
    var name: String,
    var type: ServerType
) {
    companion object {
        val CURRENT = Server(
            name = "Survival1",
            type = ServerType.SURVIVAL
        )
        val ALTERNATE = Server(
            name = "Prisons1",
            type = ServerType.PRISONS
        )

        fun create(
            name: String,
            type: ServerType
        ): Server {
            val s = Server(name = name, type = type)
            ServerRepository.insert(s)
            return s
        }
    }
}