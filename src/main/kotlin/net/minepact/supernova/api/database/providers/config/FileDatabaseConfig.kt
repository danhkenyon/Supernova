package net.minepact.supernova.api.database.providers.config

import net.minepact.supernova.api.database.providers.ProviderType

data class FileDatabaseConfig(
    val filePath: String,
    val provider: ProviderType = ProviderType.SQLITE
) : DatabaseConfig()
