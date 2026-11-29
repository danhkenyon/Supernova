package net.minepact.supernova.api.database.query.builders

import net.minepact.supernova.api.database.GenericRepository
import net.minepact.supernova.api.database.query.EntityCondition
import net.minepact.supernova.api.database.query.EntitySqlCompiler
import java.util.concurrent.CompletableFuture
import kotlin.reflect.KProperty1

class EntityUpdateBuilder<T : Any>(
    private val repository: GenericRepository<T>
) {
    private val values = linkedMapOf<KProperty1<T, *>, Any?>()
    private val conditions = mutableListOf<EntityCondition<T>>()
    private var allowAllRows = false

    fun set(property: KProperty1<T, *>, value: Any?): EntityUpdateBuilder<T> {
        values[property] = value
        return this
    }

    fun where(condition: EntityCondition<T>): EntityUpdateBuilder<T> {
        conditions += condition
        return this
    }

    fun allowAllRows(): EntityUpdateBuilder<T> {
        allowAllRows = true
        return this
    }

    fun execute(): CompletableFuture<Int> {
        require(values.isNotEmpty()) { "UPDATE requires at least one value" }
        require(conditions.isNotEmpty() || allowAllRows) {
            "UPDATE without WHERE is disabled. Call allowAllRows() explicitly."
        }

        val compiler = EntitySqlCompiler(repository, repository.queryDialect())
        val setParts = values.map { (property, value) ->
            compiler.parameters += repository.queryValue(value)
            "${compiler.column(property)} = ?"
        }

        val sql = buildString {
            append("UPDATE ${compiler.table()} SET ")
            append(setParts.joinToString(", "))

            if (conditions.isNotEmpty()) {
                append(" WHERE ")
                append(conditions.map { compiler.compile(it) }.joinToString(" AND "))
            }
        }

        return repository.queryUpdate(sql, compiler.parameters)
    }
}