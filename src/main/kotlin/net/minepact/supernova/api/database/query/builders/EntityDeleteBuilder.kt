package net.minepact.supernova.api.database.query.builders

import net.minepact.supernova.api.database.GenericRepository
import net.minepact.supernova.api.database.query.EntityCondition
import net.minepact.supernova.api.database.query.EntitySqlCompiler
import java.util.concurrent.CompletableFuture

class EntityDeleteBuilder<T : Any>(
    private val repository: GenericRepository<T>
) {
    private val conditions = mutableListOf<EntityCondition<T>>()
    private var allowAllRows = false

    fun where(condition: EntityCondition<T>): EntityDeleteBuilder<T> {
        conditions += condition
        return this
    }

    fun allowAllRows(): EntityDeleteBuilder<T> {
        allowAllRows = true
        return this
    }

    fun execute(): CompletableFuture<Int> {
        require(conditions.isNotEmpty() || allowAllRows) {
            "DELETE without WHERE is disabled. Call allowAllRows() explicitly."
        }

        val compiler = EntitySqlCompiler(repository, repository.queryDialect())
        val sql = buildString {
            append("DELETE FROM ${compiler.table()}")

            if (conditions.isNotEmpty()) {
                append(" WHERE ")
                append(conditions.map { compiler.compile(it) }.joinToString(" AND "))
            }
        }

        return repository.queryUpdate(sql, compiler.parameters)
    }
}