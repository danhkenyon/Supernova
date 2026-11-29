package net.minepact.supernova.api.database

import net.minepact.supernova.api.database.providers.DatabaseProvider
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import net.minepact.supernova.api.database.exceptions.DatabaseNoConnectionException
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.CompletionException
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object DatabaseManager {
    @Volatile
    lateinit var provider: DatabaseProvider
        private set

    private val threadCounter = AtomicInteger()

    val executor: ExecutorService = ThreadPoolExecutor(
        2, 4, 60L, TimeUnit.SECONDS, ArrayBlockingQueue(1_000), { task ->
            Thread(task, "database-worker-${threadCounter.incrementAndGet()}").apply {
                isDaemon = true
            }
        }, ThreadPoolExecutor.AbortPolicy()
    )

    @Volatile
    private var ready: CompletableFuture<Void>? = null
    @Volatile
    private var closing = false

    @Synchronized
    fun init(provider: DatabaseProvider): CompletableFuture<Void> {
        check(!closing) { "DatabaseManager is shutting down" }
        check(ready == null) { "DatabaseManager has already been initialized" }

        this.provider = provider

        val initialization = CompletableFuture.runAsync({
            try {
                provider.connect()
            } catch (ex: Exception) {
                throw CompletionException(RuntimeException("Failed to initialize database provider", ex))
            }
        }, executor)

        ready = initialization
        return initialization
    }

    fun ensureConnected() {
        if (!::provider.isInitialized || ready == null) {
            throw DatabaseNoConnectionException(
                "Database provider is not initialized. Call DatabaseManager.init(provider) first."
            )
        }
        if (closing) {
            throw IllegalStateException("DatabaseManager is shutting down")
        }
    }

    @Synchronized
    fun shutdownAsync(): CompletableFuture<Void> {
        if (closing) return CompletableFuture.completedFuture(null)

        closing = true
        executor.shutdown()

        return CompletableFuture.runAsync({
            try {
                if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                    executor.shutdownNow()
                    executor.awaitTermination(5, TimeUnit.SECONDS)
                }
            } catch (ex: InterruptedException) {
                executor.shutdownNow()
                Thread.currentThread().interrupt()
            } finally {
                if (::provider.isInitialized) {
                    try {
                        provider.disconnect()
                    } catch (_: Exception) { }
                }
            }
        })
    }

    fun <T> supplyAsync(supplier: () -> T): CompletableFuture<T> {
        ensureConnected()
        val initialization = checkNotNull(ready)
        return initialization.thenApplyAsync({ supplier() }, executor)
    }
    fun runAsync(runnable: () -> Unit): CompletableFuture<Void> {
        ensureConnected()
        val initialization = checkNotNull(ready)
        return initialization.thenRunAsync(runnable, executor)
    }
}
