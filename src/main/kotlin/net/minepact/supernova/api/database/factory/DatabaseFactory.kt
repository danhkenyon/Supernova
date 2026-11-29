package net.minepact.supernova.api.database.factory

import net.minepact.supernova.api.database.providers.DatabaseProvider
import net.minepact.supernova.api.database.providers.JdbcProvider
import net.minepact.supernova.api.database.providers.ProviderType
import net.minepact.supernova.api.database.providers.SQLiteProvider
import net.minepact.supernova.api.database.providers.config.DatabaseConfig
import net.minepact.supernova.api.database.providers.config.FileDatabaseConfig
import net.minepact.supernova.api.database.providers.config.ServerDatabaseConfig

object DatabaseFactory {
    fun create(config: DatabaseConfig): DatabaseProvider {
        return when (config) {
            is FileDatabaseConfig -> when (config.provider) {
                ProviderType.SQLITE -> SQLiteProvider("jdbc:sqlite:${config.filePath}")
                ProviderType.H2 -> JdbcProvider("jdbc:h2:file:${config.filePath};DB_CLOSE_ON_EXIT=FALSE;AUTO_SERVER=TRUE", null, null, "org.h2.Driver")
                else -> throw IllegalArgumentException("Provider ${config.provider} not supported for FileDatabaseConfig")
            }
            is ServerDatabaseConfig -> when (config.provider) {
                ProviderType.MYSQL -> {
                    val url = "jdbc:mysql://${config.host}:${config.port}/${config.database}"
                    JdbcProvider(url, config.user, config.password, "com.mysql.cj.jdbc.Driver")
                }
                ProviderType.MARIADB -> {
                    val url = "jdbc:mariadb://${config.host}:${config.port}/${config.database}"
                    JdbcProvider(url, config.user, config.password, "org.mariadb.jdbc.Driver")
                }
                ProviderType.POSTGRESQL -> {
                    val url = "jdbc:postgresql://${config.host}:${config.port}/${config.database}"
                    JdbcProvider(url, config.user, config.password, "org.postgresql.Driver")
                }
                ProviderType.H2 -> {
                    val url = "jdbc:h2:tcp://${config.host}:${config.port}/${config.database}"
                    JdbcProvider(url, config.user, config.password, "org.h2.Driver")
                }
                ProviderType.SQLITE -> throw IllegalArgumentException("SQLite is file-based; use FileDatabaseConfig")
                ProviderType.MONGODB -> throw UnsupportedOperationException("MongoDB provider not implemented yet")
            }
        }
    }
}