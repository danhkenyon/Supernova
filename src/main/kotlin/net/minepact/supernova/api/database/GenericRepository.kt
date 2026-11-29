package net.minepact.supernova.api.database

import net.minepact.supernova.api.database.annotations.*
import net.minepact.supernova.api.database.annotations.Repository as RepoAnn
import net.minepact.supernova.api.database.json.JsonUtil
import net.minepact.supernova.api.database.exceptions.*
import net.minepact.supernova.api.database.query.builders.EntityDeleteBuilder
import net.minepact.supernova.api.database.query.builders.EntityInsertBuilder
import net.minepact.supernova.api.database.query.builders.EntitySelectBuilder
import net.minepact.supernova.api.database.query.builders.EntityUpdateBuilder
import java.sql.*
import java.util.*
import kotlin.reflect.*
import kotlin.reflect.full.*
import org.slf4j.LoggerFactory
import java.util.concurrent.CompletableFuture
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type

@Suppress("UNCHECKED_CAST")
open class GenericRepository<T : Any> {
    protected val kClass: KClass<T>
    private val logger: org.slf4j.Logger
    val tableName: String
    private val props: List<KProperty1<T, *>>
    private val pkProps: List<KProperty1<T, *>>
    private val autoIncrement: Boolean

    constructor(kClass: KClass<T>) {
        this.kClass = kClass
        logger = LoggerFactory.getLogger(kClass.java)

        val repoAnn = kClass.findAnnotation<RepoAnn>() ?: throw IllegalArgumentException("Class ${kClass.simpleName} is not annotated with @Repository")
        tableName = repoAnn.table
        props = kClass.memberProperties.toList()
        pkProps = props.filter { it.findAnnotation<PrimaryKey>() != null }
        autoIncrement = (pkProps.size == 1) && (pkProps.first().findAnnotation<AutoIncrement>() != null)
    }
    constructor() {
        val inferred = inferClass() ?: throw IllegalArgumentException("Could not infer generic type for repository; please provide KClass<T>")
        this.kClass = inferred
        logger = LoggerFactory.getLogger(kClass.java)

        val repoAnn = kClass.findAnnotation<RepoAnn>() ?: throw IllegalArgumentException("Class ${kClass.simpleName} is not annotated with @Repository")
        tableName = repoAnn.table
        props = kClass.memberProperties.toList()
        pkProps = props.filter { it.findAnnotation<PrimaryKey>() != null }
        autoIncrement = (pkProps.size == 1) && (pkProps.first().findAnnotation<AutoIncrement>() != null)
    }

    private fun inferClass(): KClass<T>? {
        var current: Type? = this::class.java.genericSuperclass
        while (current != null) {
            if (current is ParameterizedType) {
                val args = current.actualTypeArguments
                if (args.isNotEmpty()) {
                    val cls = when (val arg = args[0]) {
                        is Class<*> -> arg.kotlin
                        is ParameterizedType -> (arg.rawType as? Class<*>)?.kotlin
                        else -> null
                    }
                    if (cls != null) return cls as KClass<T>
                }
            }
            current = (current as? Class<*>)?.genericSuperclass
        }
        return null
    }

    private fun escapeIdentifier(name: String): String {
        val dialect = try { DatabaseManager.provider.dialect() } catch (_: Exception) { "generic" }
        return when (dialect) {
            "mysql" -> "`$name`"
            else -> "\"$name\""
        }
    }
    private fun escapedTableName(): String = escapeIdentifier(tableName)

    fun createTableIfNeeded(): CompletableFuture<Void> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.runAsync {
            val indexStatements = mutableListOf<String>()
            val fkConstraints = mutableListOf<String>()

            val dialect = try {
                DatabaseManager.provider.dialect()
            } catch (_: Exception) {
                "generic"
            }

            val columns = props.map { prop ->
                val colAnn = prop.findAnnotation<Column>()
                val colName = colAnn?.name?.ifEmpty { prop.name } ?: prop.name
                val escColName = escapeIdentifier(colName)
                val type = sqlTypeFor(prop)

                val isNullable = prop.returnType.isMarkedNullable || prop.findAnnotation<Nullable>() != null
                val nullSql = if (isNullable || pkProps.contains(prop)) "" else "NOT NULL"
                var uniqueSql = if (prop.findAnnotation<Unique>() != null) "UNIQUE" else ""

                val secondary = prop.findAnnotation<SecondaryKey>()
                if (secondary != null) {
                    if (secondary.unique) uniqueSql =
                        listOf(uniqueSql, "UNIQUE").filter { it.isNotBlank() }.joinToString(" ")
                    val rawIdxName = secondary.name.ifEmpty { "idx_${tableName}_$colName" }
                    val idxName = escapeIdentifier(rawIdxName)
                    val escTable = escapedTableName()
                    val idxSql =
                        if (dialect == "mysql") "CREATE INDEX $idxName ON $escTable ($escColName)" else "CREATE INDEX IF NOT EXISTS $idxName ON $escTable ($escColName)"
                    indexStatements.add(idxSql)
                }

                val fk = prop.findAnnotation<ForeignKey>()
                if (fk != null) {
                    val refTable = escapeIdentifier(fk.table)
                    val refCol = escapeIdentifier(fk.column)
                    val cascadeSql = if (fk.cascade) " ON DELETE CASCADE" else ""
                    fkConstraints.add("FOREIGN KEY ($escColName) REFERENCES $refTable($refCol)$cascadeSql")
                }

                val pkHere = if (pkProps.contains(prop) && autoIncrement && pkProps.size == 1) {
                    when (dialect) {
                        "mysql" -> "PRIMARY KEY AUTO_INCREMENT"
                        "sqlite" -> "PRIMARY KEY AUTOINCREMENT"
                        else -> "PRIMARY KEY"
                    }
                } else ""

                val indexAnn = prop.findAnnotation<Index>()
                if (indexAnn != null) {
                    val rawIdxName = indexAnn.name.ifEmpty { "idx_${tableName}_$colName" }
                    val idxName = escapeIdentifier(rawIdxName)
                    val escTable = escapedTableName()
                    val idxSql =
                        if (dialect == "mysql") "CREATE INDEX $idxName ON $escTable ($escColName)" else "CREATE INDEX IF NOT EXISTS $idxName ON $escTable ($escColName)"
                    indexStatements.add(idxSql)
                }

                listOf(
                    escColName, type, pkHere, nullSql, uniqueSql
                ).filter { it.isNotBlank() }.joinToString(" ")
            }

            val allDefs = mutableListOf<String>()
            allDefs.addAll(columns)

            if (pkProps.isNotEmpty()) {
                if (!(autoIncrement && pkProps.size == 1)) {
                    val pkCols = pkProps.map { escapeIdentifier(columnName(it)) }.joinToString(", ")
                    allDefs.add("PRIMARY KEY ($pkCols)")
                }
            }

            if (fkConstraints.isNotEmpty()) allDefs.addAll(fkConstraints)

            val sql = "CREATE TABLE IF NOT EXISTS ${escapedTableName()} (${allDefs.joinToString(", ")})"
            try {
                DatabaseManager.provider.executeUpdate(sql)
            } catch (ex: Exception) {
                val msg = ex.message ?: ""
                if (msg.contains("already exists", ignoreCase = true) || msg.contains("Duplicate", ignoreCase = true)) {
                    throw TableAlreadyExistsException(
                        "Failed to create a table. The table '${tableName}' already exists.",
                        ex
                    )
                }
                throw TableCreationException("Failed to create table '${tableName}': ${ex.message}", ex)
            }

            for (idx in indexStatements) try {
                DatabaseManager.provider.executeUpdate(idx)
            } catch (ex: Exception) {
                logger.warn("Failed to create index for table {}: {}", tableName, ex.message)
            }
        }
    }

    private fun sqlTypeFor(prop: KProperty1<T, *>): String {
        val returnClass = (prop.returnType.classifier as? KClass<*>)
        val dialect = try { DatabaseManager.provider.dialect() } catch (_: Exception) { "generic" }

        return when (returnClass) {
            Int::class, Long::class, Integer::class, java.lang.Long::class -> "INTEGER"
            Double::class, Float::class, java.lang.Double::class, java.lang.Float::class -> "REAL"
            Boolean::class, java.lang.Boolean::class -> "INTEGER"
            String::class, Char::class, java.lang.String::class -> {
                if (dialect == "mysql") "VARCHAR(191)" else "TEXT"
            }
            else -> if (dialect == "mysql") "VARCHAR(191)" else "TEXT"
        }
    }
    private fun columnName(prop: KProperty1<T, *>): String {
        val ann = prop.findAnnotation<Column>()
        return ann?.name?.ifEmpty { prop.name } ?: prop.name
    }

    private fun propValueForSql(value: Any?): Any? {
        return when (value) {
            null -> null
            is String, is Number, is Boolean -> value
            is UUID -> value.toString()
            is Enum<*> -> value.name
            else -> JsonUtil.toJson(value)
        }
    }
    private fun renderSqlWithParams(sql: String, params: List<Any?>): String {
        val out = StringBuilder()
        var paramIndex = 0
        for (ch in sql) {
            if (ch == '?') {
                val p = if (paramIndex < params.size) params[paramIndex++] else null
                val formatted = when (p) {
                    null -> "NULL"
                    is Number, is Boolean -> p.toString()
                    else -> "'" + p.toString().replace("'", "''") + "'"
                }
                out.append(formatted)
            } else out.append(ch)
        }
        return out.toString()
    }
    private fun findByUnique(entity: T): T? {
        val uniqueProps = props.filter { it.findAnnotation<Unique>() != null }
        if (uniqueProps.isEmpty()) return null
        val whereCols = uniqueProps.map { escapeIdentifier(columnName(it)) }
        val whereSql = whereCols.joinToString(" AND ") { "$it=?" }
        val lookupSql = "SELECT * FROM ${escapedTableName()} WHERE $whereSql LIMIT 1"
        val lookupParams = uniqueProps.map { propValueForSql(it.get(entity)) }
        var found: T? = null

        DatabaseManager.provider.executeQuery(lookupSql, lookupParams) { rs ->
            if (rs.next()) found = readFromResultSet(rs)
        }
        return found
    }

    fun insertInto(entity: T): CompletableFuture<T> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.supplyAsync {
            var resultEntity: T = entity

            val insertProps = props.filter { !(autoIncrement && pkProps.size == 1 && pkProps.contains(it)) }
            val colsEsc = insertProps.map { escapeIdentifier(columnName(it)) }
            val placeholders = insertProps.map { "?" }
            val params = insertProps.map { propValueForSql(it.get(entity)) }
            val sql = "INSERT INTO ${escapedTableName()} (${colsEsc.joinToString(",")}) VALUES (${placeholders.joinToString(",")})"

            try {
                logger.info("Insert into {}: sql='{}' params={} entity={}", tableName, sql, params, entity)
                logger.debug("Executing (rendered) SQL: {}", renderSqlWithParams(sql, params))
            } catch (_: Exception) {
                println("Insert into $tableName: sql='$sql' params=$params entity=$entity")
            }

            if (autoIncrement) {
                val generatedKey = try {
                    DatabaseManager.provider.executeUpdateAndReturnGeneratedKey(sql, params)
                } catch (ex: Exception) {
                    val msg = ex.message ?: ""
                    if (msg.contains("Duplicate", ignoreCase = true) || msg.contains("1062")) {
                        try {
                            val found = findByUnique(entity)
                            if (found != null) {
                                logger.warn("Duplicate insert detected, returning existing entity for {}", tableName)
                                resultEntity = found
                                throw DuplicateEntryException("Failed to insert into '${tableName}'. Duplicate entry.", ex)
                            }
                        } catch (_: Exception) {}
                    }

                    if (resultEntity == entity) {
                        logger.error("Insert failed for {} SQL: {} params={} entity={}", tableName, sql, params, entity, ex)
                        throw DatabaseOperationException("Failed to insert into '${tableName}': ${ex.message}", ex)
                    }
                    null
                }

                if (resultEntity === entity) {
                    if (generatedKey != null && pkProps.isNotEmpty()) {
                        val pkProp = pkProps.first()
                        val expectedClass = (pkProp.returnType.classifier as? KClass<*>)
                        val keyValue: Any = when (expectedClass) {
                            Int::class -> generatedKey.toInt()
                            Long::class -> generatedKey
                            String::class -> generatedKey.toString()
                            else -> generatedKey
                        }

                        try {
                            if (pkProp is KMutableProperty1) {
                                (pkProp as KMutableProperty1<T, Any?>).set(entity, keyValue)
                                resultEntity = entity
                            } else {
                                val primary = kClass.primaryConstructor
                                if (primary != null) {
                                    val args = mutableMapOf<KParameter, Any?>()
                                    for (param in primary.parameters) {
                                        val matching = props.find { it.name == param.name }
                                        if (matching != null) args[param] = if (matching == pkProp) keyValue else matching.get(entity)
                                    }
                                    resultEntity = primary.callBy(args)
                                } else resultEntity = entity
                            }
                        } catch (_: Exception) { resultEntity = entity }
                    } else resultEntity = entity
                }
            } else {
                try {
                    logger.debug("Executing (rendered) SQL: {}", renderSqlWithParams(sql, params))
                    DatabaseManager.provider.executeUpdate(sql, params)
                    resultEntity = entity
                } catch (ex: Exception) {
                    val msg = ex.message ?: ""
                    if (msg.contains("Duplicate", ignoreCase = true) || msg.contains("1062")) {
                        try {
                            val found = findByUnique(entity)
                            if (found != null) {
                                logger.warn("Duplicate insert detected, returning existing entity for {}", tableName)
                                resultEntity = found
                                throw DuplicateEntryException("Failed to insert into '${tableName}'. Duplicate entry.", ex)
                            }
                        } catch (_: Exception) {}
                    }

                    if (resultEntity === entity) {
                        logger.error("Insert failed for {} SQL: {} params={} entity={} | {}", tableName, sql, renderSqlWithParams(sql, params), params, entity)
                        throw DatabaseOperationException("Failed to insert into '${tableName}': ${ex.message}", ex)
                    }
                }
            }

            resultEntity
        }
    }
    fun updateValue(entity: T): CompletableFuture<Void> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.runAsync {
            if (pkProps.isEmpty()) throw IllegalStateException("No primary key defined for $tableName")
            val pkValues = pkProps.map { it.get(entity) }
            if (pkValues.any { it == null }) throw IllegalStateException("Primary key value is null")

            val updateProps = props.filter { !pkProps.contains(it) }
            val sets = updateProps.map { "${escapeIdentifier(columnName(it))}=?" }
            val params = updateProps.map { propValueForSql(it.get(entity)) } + pkValues.map { propValueForSql(it) }
            val whereClause = pkProps.map { "${escapeIdentifier(columnName(it))}=?" }.joinToString(" AND ")
            val sql = "UPDATE ${escapedTableName()} SET ${sets.joinToString(",")} WHERE $whereClause"

            try {
                logger.info("Update {}: sql='{}' params={} entity={}", tableName, sql, params, entity)
                logger.debug("Executing (rendered) SQL: {}", renderSqlWithParams(sql, params))
            } catch (_: Exception) {}

            try { DatabaseManager.provider.executeUpdate(sql, params) } catch (ex: Exception) {
                try { logger.error("Update failed for {} SQL: {} rendered: {} params={} entity={}", tableName, sql, renderSqlWithParams(sql, params), params, entity, ex) } catch (_: Exception) {}
                throw DatabaseOperationException("Failed to update '${tableName}': ${ex.message}", ex)
            }
        }
    }
    fun deleteFrom(entity: T): CompletableFuture<Void> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.runAsync {
            if (pkProps.isEmpty()) throw IllegalStateException("No primary key defined for $tableName")
            val pkValues = pkProps.map { it.get(entity) }
            if (pkValues.any { it == null }) throw IllegalStateException("Primary key value is null")
            val whereClause = pkProps.map { "${escapeIdentifier(columnName(it))}= ?" }.joinToString(" AND ")
            val sql = "DELETE FROM ${escapedTableName()} WHERE $whereClause"

            try {
                val params = pkValues.map { propValueForSql(it) }
                logger.info("Delete from {}: sql='{}' params={} entity={}", tableName, sql, params, entity)
                logger.debug("Executing (rendered) SQL: {}", renderSqlWithParams(sql, params))
            } catch (_: Exception) {}

            try { DatabaseManager.provider.executeUpdate(sql, pkValues.map { propValueForSql(it) }) } catch (ex: Exception) {
                try { logger.error("Delete failed for {} SQL: {} rendered: {} params={} entity={}", tableName, sql, renderSqlWithParams(sql, pkValues.map { propValueForSql(it) }), pkValues, entity, ex) } catch (_: Exception) {}
                throw DatabaseOperationException("Failed to delete from '${tableName}': ${ex.message}", ex)
            }
        }
    }

    internal fun queryColumn(property: KProperty1<T, *>): String {
        val actualProperty = props.firstOrNull { it.name == property.name }
            ?: throw IllegalArgumentException("Property '${property.name}' does not belong to ${kClass.simpleName}")

        return columnName(actualProperty)
    }
    internal fun queryValue(value: Any?): Any? = propValueForSql(value)
    internal fun queryDialect(): String = DatabaseManager.provider.dialect()

    internal fun querySelect(
        sql: String,
        params: List<Any?>
    ): CompletableFuture<List<T>> {
        DatabaseManager.ensureConnected()

        return DatabaseManager.supplyAsync {
            val results = mutableListOf<T>()

            DatabaseManager.provider.executeQuery(sql, params) { rs ->
                while (rs.next()) {
                    results += readFromResultSet(rs)
                }
            }

            results
        }
    }
    internal fun queryUpdate(
        sql: String,
        params: List<Any?>
    ): CompletableFuture<Int> {
        DatabaseManager.ensureConnected()

        return DatabaseManager.supplyAsync {
            DatabaseManager.provider.executeUpdate(sql, params)
        }
    }
    internal fun queryInsert(
        sql: String,
        params: List<Any?>
    ): CompletableFuture<Long?> {
        DatabaseManager.ensureConnected()

        return DatabaseManager.supplyAsync {
            DatabaseManager.provider.executeUpdateAndReturnGeneratedKey(sql, params)
        }
    }

    fun query(): EntitySelectBuilder<T> = EntitySelectBuilder(this)
    fun insertQuery(): EntityInsertBuilder<T> = EntityInsertBuilder(this)
    fun updateQuery(): EntityUpdateBuilder<T> = EntityUpdateBuilder(this)
    fun deleteQuery(): EntityDeleteBuilder<T> = EntityDeleteBuilder(this)

    fun findById(id: Any): CompletableFuture<Optional<T>> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.supplyAsync {
            if (pkProps.isEmpty()) throw IllegalStateException("No primary key defined for $tableName")

            val (whereSql, params) = buildPrimaryKeyWhereAndParams(id)
            val sql = "SELECT * FROM ${escapedTableName()} WHERE $whereSql LIMIT 1"
            var found: T? = null
            try {
                DatabaseManager.provider.executeQuery(sql, params) { if (it.next()) { found = readFromResultSet(it) } }
            } catch (ex: Exception) {
                throw DatabaseOperationException("Failed to query '${tableName}' by id: ${ex.message}", ex)
            }
            Optional.ofNullable(found)
        }
    }
    fun findAll(): CompletableFuture<List<T>> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.supplyAsync {
            val sql = "SELECT * FROM ${escapedTableName()}"
            val list = mutableListOf<T>()
            try {
                DatabaseManager.provider.executeQuery(sql) { while (it.next()) list.add(readFromResultSet(it)) }
            } catch (ex: Exception) {
                throw DatabaseOperationException("Failed to query all rows from '${tableName}': ${ex.message}", ex)
            }
            list
        }
    }

    fun select(column: String, value: Any?): CompletableFuture<List<T>> {
        DatabaseManager.ensureConnected()
        return DatabaseManager.supplyAsync {
            val escCol = escapeIdentifier(column)
            val sql = "SELECT * FROM ${escapedTableName()} WHERE $escCol = ?"
            val param = propValueForSql(value)
            val list = mutableListOf<T>()

            try {
                DatabaseManager.provider.executeQuery(sql, listOf(param)) { rs ->
                    while (rs.next()) list.add(readFromResultSet(rs))
                }
            } catch (ex: Exception) {
                logger.error("Select failed for {} SQL: {} param={}", tableName, sql, param, ex)
                throw DatabaseOperationException("Failed to select from '${tableName}' where ${column}=${value}: ${ex.message}", ex)
            }
            list
        }
    }
    fun selectSerialized(column: String, valueObj: Any): CompletableFuture<List<T>> {
        val serialized = JsonUtil.toJson(valueObj)
        return select(column, serialized)
    }

    private fun buildPrimaryKeyWhereAndParams(id: Any?): Pair<String, List<Any?>> {
        if (pkProps.isEmpty()) throw IllegalStateException("No primary key defined for $tableName")
        if (pkProps.size == 1) {
            val col = escapeIdentifier(columnName(pkProps.first()))
            return Pair("$col = ?", listOf(propValueForSql(id)))
        }

        when (id) {
            is Map<*, *> -> {
                val parts = mutableListOf<String>()
                val params = mutableListOf<Any?>()
                for (prop in pkProps) {
                    val name = columnName(prop)
                    val value = if (id.containsKey(name)) id[name] else if (id.containsKey(prop.name)) id[prop.name] else null
                    parts.add("${escapeIdentifier(name)} = ?")
                    params.add(propValueForSql(value))
                }
                return Pair(parts.joinToString(" AND "), params)
            }
            is List<*> -> {
                if (id.size != pkProps.size) throw IllegalArgumentException("Provided key parts do not match composite primary key length")
                val parts = pkProps.map { "${escapeIdentifier(columnName(it))} = ?" }
                val params = id.map { propValueForSql(it) }
                return Pair(parts.joinToString(" AND "), params)
            }
            is Array<*> -> {
                if (id.size != pkProps.size) throw IllegalArgumentException("Provided key parts do not match composite primary key length")
                val parts = pkProps.map { "${escapeIdentifier(columnName(it))} = ?" }
                val params = id.map { propValueForSql(it) }
                return Pair(parts.joinToString(" AND "), params)
            }
            is Pair<*, *> -> {
                val list = listOf(id.first, id.second)
                if (list.size != pkProps.size) throw IllegalArgumentException("Provided key parts do not match composite primary key length")
                val parts = pkProps.map { "${escapeIdentifier(columnName(it))} = ?" }
                val params = list.map { propValueForSql(it) }
                return Pair(parts.joinToString(" AND "), params)
            }
            else -> throw IllegalArgumentException("Composite primary key requires Map or List/Array/Pair for id parameter")
        }
    }
    private fun readFromResultSet(rs: ResultSet): T {
        val primary = kClass.primaryConstructor ?: throw IllegalStateException("No primary constructor for ${kClass.simpleName}")
        val args = mutableMapOf<KParameter, Any?>()
        for (param in primary.parameters) {
            val prop = props.find { it.name == param.name } ?: continue
            val colName = columnName(prop)

            val value: Any? = when (val classifier = (prop.returnType.classifier as? KClass<*>)) {
                Int::class -> rs.getObject(colName)?.let { (it as Number).toInt() }
                Long::class -> rs.getObject(colName)?.let { (it as Number).toLong() }
                Double::class -> rs.getObject(colName)?.let { (it as Number).toDouble() }
                Float::class -> rs.getObject(colName)?.let { (it as Number).toFloat() }
                Boolean::class -> {
                    val obj = rs.getObject(colName) ?: continue
                    when (obj) {
                        is Boolean -> obj
                        is Number -> obj.toInt() != 0
                        is String -> obj.equals("1", ignoreCase = true) || obj.equals("true", ignoreCase = true)
                        else -> null
                    }
                }
                String::class -> rs.getString(colName)
                UUID::class -> {
                    val obj = try { rs.getObject(colName) } catch (_: Exception) { null }
                    when (obj) {
                        is UUID -> obj
                        is String -> try { UUID.fromString(obj) } catch (_: Exception) { null }
                        else -> {
                            try {
                                val str = rs.getString(colName)
                                if (str != null) UUID.fromString(str) else null
                            } catch (_: Exception) { null }
                        }
                    }
                }

                else -> {
                    val txt = rs.getString(colName)
                    if (txt == null) null else try {
                        // Handle enums generically: if the target classifier is an enum type, convert by name
                        if (classifier != null && classifier.java.isEnum) {
                            try {
                                val enumClass = classifier.java as Class<out Enum<*>>
                                java.lang.Enum.valueOf(enumClass, txt)
                            } catch (_: Exception) { null }
                        } else if (classifier == List::class || classifier == Collection::class) {
                            val argType = prop.returnType.arguments.firstOrNull()?.type?.classifier as? KClass<*>
                            if (argType != null) {
                                val javaType = JsonUtil.mapper.typeFactory.constructCollectionType(ArrayList::class.java, argType.java)
                                JsonUtil.mapper.readValue(txt, javaType)
                            } else JsonUtil.mapper.readValue(txt, Any::class.java)
                        } else {
                            val target = classifier?.java ?: Any::class.java
                            JsonUtil.mapper.readValue(txt, target)
                        }
                    } catch (ex: Exception) { txt }
                }
            }
            args[param] = value
        }
        return primary.callBy(args)
    }
}