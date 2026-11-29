package net.minepact.supernova.api.database.query.builders

import net.minepact.supernova.api.database.GenericRepository
import net.minepact.supernova.api.database.query.EntitySqlCompiler
import java.util.concurrent.CompletableFuture
import kotlin.reflect.KProperty1

class EntityInsertBuilder<T : Any>(
    private val repository: GenericRepository<T>
) {
    private val values = linkedMapOf<KProperty1<T, *>, Any?>()

    fun set(property: KProperty1<T, *>, value: Any?): EntityInsertBuilder<T> {
        values[property] = value
        return this
    }

    fun execute(): CompletableFuture<Long?> {
        require(values.isNotEmpty()) { "INSERT requires at least one value" }

        val compiler = EntitySqlCompiler(repository, repository.queryDialect())
        val columns = values.keys.map { compiler.column(it) }
        val placeholders = values.values.map {
            compiler.parameters += repository.queryValue(it)
            "?"
        }

        val sql = """
            INSERT INTO ${compiler.table()}
            (${columns.joinToString(", ")})
            VALUES (${placeholders.joinToString(", ")})
        """.trimIndent()

        return repository.queryInsert(sql, compiler.parameters)
    }
}