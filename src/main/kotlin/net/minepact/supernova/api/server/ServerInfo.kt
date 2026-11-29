package net.minepact.supernova.api.server

data class ServerInfo(
    val name: String,
    val type: ServerType,
    val port: Int,
)
