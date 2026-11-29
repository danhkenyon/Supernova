package net.minepact.supernova.api.database.query

import net.minepact.supernova.api.database.GenericRepository
import kotlin.reflect.KProperty1

internal class EntitySqlCompiler<T : Any>(
    private val repository: GenericRepository<T>,
    private val dialect: String
) {
    val parameters = mutableListOf<Any?>()

    private fun identifier(name: String): String {
        val escaped = name.replace("\"", "\"\"").replace("`", "``")
        return if (dialect == "mysql") "`$escaped`" else "\"$escaped\""
    }

    fun table(): String = identifier(repository.tableName)
    fun column(property: KProperty1<T, *>): String = identifier(repository.queryColumn(property))

    fun compile(condition: EntityCondition<T>): String =
        when (condition) {
            is EntityCondition.Comparison -> {
                val col = column(condition.property)

                if (condition.value == null) {
                    when (condition.operator) {
                        EntityOperator.EQUALS -> "$col IS NULL"
                        EntityOperator.NOT_EQUALS -> "$col IS NOT NULL"
                        else -> throw IllegalArgumentException("NULL cannot be used with ${condition.operator}")
                    }
                } else {
                    parameters += repository.queryValue(condition.value)
                    "$col ${condition.operator.sql} ?"
                }
            }
            is EntityCondition.IsNull -> {
                val col = column(condition.property)
                if (condition.negated) "$col IS NOT NULL" else "$col IS NULL"
            }
            is EntityCondition.In -> {
                require(condition.values.isNotEmpty()) { "IN/NOT IN requires at least one value" }
                val placeholders = condition.values.map {
                    parameters += repository.queryValue(it)
                    "?"
                }

                val operator = if (condition.negated) "NOT IN" else "IN"
                "${column(condition.property)} $operator (${placeholders.joinToString(", ")})"
            }
            is EntityCondition.Between -> {
                parameters += repository.queryValue(condition.lower)
                parameters += repository.queryValue(condition.upper)
                "${column(condition.property)} BETWEEN ? AND ?"
            }
            is EntityCondition.Junction -> {
                "(${compile(condition.left)} ${condition.operator} ${compile(condition.right)})"
            }
        }
}