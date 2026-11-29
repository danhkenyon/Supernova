package net.minepact.supernova.api.database.providers.config

import net.minepact.supernova.api.database.providers.ProviderType

data class ServerDatabaseConfig(
    val host: String,
    val port: Int,
    val database: String,
    val user: String? = null,
    val password: String? = null,
    val provider: ProviderType
) : DatabaseConfig()