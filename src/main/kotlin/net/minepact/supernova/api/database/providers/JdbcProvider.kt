package net.minepact.supernova.api.database.providers

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import net.minepact.supernova.api.database.json.JsonUtil
import java.sql.Connection
import java.sql.PreparedStatement
import java.sql.ResultSet

class JdbcProvider(
    private val url: String,
    private val user: String? = null,
    private val password: String? = null,
    private val driverClassName: String? = null
) : DatabaseProvider {
    @Volatile
    private var dataSource: HikariDataSource? = null

    @Synchronized
    override fun connect() {
        if (dataSource != null && dataSource?.isClosed == false) return

        val config = HikariConfig().apply {
            jdbcUrl = url
            username = user
            password = password
            driverClassName?.let { this.driverClassName = it }

            maximumPoolSize = 10
            minimumIdle = 1
            connectionTimeout = 10_000
            validationTimeout = 5_000
            poolName = "MinecraftDatabasePool"
        }

        dataSource = HikariDataSource(config)
    }

    @Synchronized
    override fun disconnect() {
        dataSource?.close()
        dataSource = null
    }

    private fun connection(): Connection {
        val source = dataSource ?: throw IllegalStateException("Database provider is not connected")
        check(!source.isClosed) { "Database connection pool is closed" }
        return source.connection
    }

    private fun prepare(
        connection: Connection,
        sql: String,
        params: List<Any?> = emptyList(),
        returnGeneratedKeys: Boolean = false
    ): PreparedStatement {
        val statement = if (returnGeneratedKeys) connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)
        else connection.prepareStatement(sql)

        try {
            for ((i, value) in params.withIndex()) {
                val index = i + 1
                when (value) {
                    null -> statement.setObject(index, null)
                    is Int -> statement.setInt(index, value)
                    is Long -> statement.setLong(index, value)
                    is Double -> statement.setDouble(index, value)
                    is Float -> statement.setFloat(index, value)
                    is Boolean -> statement.setBoolean(index, value)
                    is String -> statement.setString(index, value)
                    else -> statement.setString(index, JsonUtil.toJson(value))
                }
            }
            return statement
        } catch (ex: Exception) {
            statement.close()
            throw ex
        }
    }

    override fun executeUpdate(sql: String, params: List<Any?>): Int {
        connection().use { connection ->
            prepare(connection, sql, params).use { statement ->
                return statement.executeUpdate()
            }
        }
    }

    override fun executeUpdateAndReturnGeneratedKey(
        sql: String,
        params: List<Any?>
    ): Long? {
        connection().use { connection ->
            prepare(connection, sql, params, true).use { statement ->
                if (statement.executeUpdate() == 0) return null

                statement.generatedKeys.use { keys ->
                    return if (keys.next()) keys.getLong(1) else null
                }
            }
        }
    }

    override fun executeQuery(
        sql: String,
        params: List<Any?>,
        handler: (ResultSet) -> Unit
    ) {
        connection().use { connection ->
            prepare(connection, sql, params).use { statement ->
                statement.executeQuery().use { resultSet ->
                    handler(resultSet)
                }
            }
        }
    }

    override fun dialect(): String {
        val normalizedUrl = url.lowercase()
        return if (
            normalizedUrl.startsWith("jdbc:mysql:") ||
            normalizedUrl.startsWith("jdbc:mariadb:") ||
            driverClassName?.lowercase()?.contains("mysql") == true
        ) "mysql" else "generic"
    }
}
