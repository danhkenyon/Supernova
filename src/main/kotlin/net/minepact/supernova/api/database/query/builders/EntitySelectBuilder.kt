package net.minepact.supernova.api.database.query.builders

import net.minepact.supernova.api.database.GenericRepository
import net.minepact.supernova.api.database.query.EntityCondition
import net.minepact.supernova.api.database.query.EntitySqlCompiler
import net.minepact.supernova.api.database.query.SortDirection
import net.minepact.supernova.api.database.query.or
import java.util.concurrent.CompletableFuture
import kotlin.collections.plusAssign
import kotlin.reflect.KProperty1

class EntitySelectBuilder<T : Any>(
    private val repository: GenericRepository<T>
) {
    private val conditions = mutableListOf<EntityCondition<T>>()
    private val ordering = mutableListOf<Pair<KProperty1<T, *>, SortDirection>>()
    private var maxResults: Int? = null
    private var resultOffset: Int? = null
    private var distinctResults = false

    fun where(condition: EntityCondition<T>): EntitySelectBuilder<T> {
        conditions += condition
        return this
    }

    fun and(condition: EntityCondition<T>): EntitySelectBuilder<T> =
        where(condition)

    fun or(condition: EntityCondition<T>): EntitySelectBuilder<T> {
        if (conditions.isEmpty()) {
            conditions += condition
        } else {
            val previous = conditions.removeAt(conditions.lastIndex)
            conditions plusAssign previous or condition
        }
        return this
    }

    fun orderBy(
        property: KProperty1<T, *>,
        direction: SortDirection = SortDirection.ASC
    ): EntitySelectBuilder<T> {
        ordering += property to direction
        return this
    }

    fun limit(value: Int): EntitySelectBuilder<T> {
        require(value > 0) { "Limit must be greater than zero" }
        maxResults = value
        return this
    }

    fun offset(value: Int): EntitySelectBuilder<T> {
        require(value >= 0) { "Offset cannot be negative" }
        resultOffset = value
        return this
    }

    fun distinct(): EntitySelectBuilder<T> {
        distinctResults = true
        return this
    }

    fun execute(): CompletableFuture<List<T>> {
        val compiler = EntitySqlCompiler(repository, repository.queryDialect())
        val sql = buildString {
            append("SELECT ")
            if (distinctResults) append("DISTINCT ")
            append("* FROM ")
            append(compiler.table())

            if (conditions.isNotEmpty()) {
                append(" WHERE ")
                append(conditions.map { compiler.compile(it) }.joinToString(" AND "))
            }

            if (ordering.isNotEmpty()) {
                append(" ORDER BY ")
                append(
                    ordering.joinToString(", ") { (property, direction) ->
                        "${compiler.column(property)} ${direction.name}"
                    }
                )
            }

            maxResults?.let { append(" LIMIT $it") }
            resultOffset?.let { append(" OFFSET $it") }
        }

        return repository.querySelect(sql, compiler.parameters)
    }
}