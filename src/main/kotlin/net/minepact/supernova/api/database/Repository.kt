package net.minepact.supernova.api.database

import java.util.concurrent.CompletableFuture
import kotlin.reflect.KClass

open class Repository<T : Any> : GenericRepository<T> {
    constructor(kClass: KClass<T>) : super(kClass)
    constructor() : super()

    fun insert(obj: T): CompletableFuture<T> = insertInto(obj)
    fun update(obj: T): CompletableFuture<Void> = updateValue(obj)
    fun delete(obj: T): CompletableFuture<Void> = deleteFrom(obj)
}