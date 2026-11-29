package net.minepact.supernova.api.database.providers

import java.sql.ResultSet

sealed interface DatabaseProvider {
    fun connect()
    fun disconnect()
    fun executeUpdate(sql: String, params: List<Any?> = emptyList()): Int
    fun executeUpdateAndReturnGeneratedKey(sql: String, params: List<Any?> = emptyList()): Long?
    fun executeQuery(sql: String, params: List<Any?> = emptyList(), handler: (ResultSet) -> Unit)

    // providers can override to return "mysql" "sqlite"
    fun dialect(): String = "generic"
}