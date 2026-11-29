package net.minepact.supernova.api.database

import io.github.classgraph.ClassGraph
import net.minepact.supernova.api.database.annotations.Repository as RepoAnn
import org.slf4j.LoggerFactory
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ConcurrentHashMap
import kotlin.reflect.KClass

@Suppress("UNCHECKED_CAST")
object RepositoryManager {
    private val repositories = ConcurrentHashMap<KClass<*>, Repository<*>>()
    private val logger = LoggerFactory.getLogger(RepositoryManager::class.java)

    fun <T : Any> register(kClass: KClass<T>): CompletableFuture<Repository<T>> {
        val repository = repositories.computeIfAbsent(kClass) { Repository(kClass) } as Repository<T>
        return repository.createTableIfNeeded()
            .thenApply { repository }
            .whenComplete { _, error ->
                if (error != null) {
                    logger.error(
                        "Could not create table for {}",
                        kClass.simpleName,
                        error
                    )
                }
            }
    }
    inline fun <reified T : Any> register(): CompletableFuture<Repository<T>> = register(T::class)

    fun <T : Any> getRepository(kClass: KClass<T>): Repository<T> {
        return repositories[kClass] as? Repository<T>
            ?: throw IllegalStateException(
                "Repository for ${kClass.simpleName} is not registered"
            )
    }
    inline fun <reified T : Any> get(): Repository<T> = getRepository(T::class)

    fun all(): Collection<Repository<*>> = repositories.values.toList()

    fun register(vararg packageRoots: String): CompletableFuture<List<Repository<*>>> {
        val roots = if (packageRoots.isEmpty()) {
            arrayOf("net.minepact")
        } else {
            packageRoots
        }

        return DatabaseManager.supplyAsync {
            val classes = ClassGraph()
                .enableAllInfo()
                .acceptPackages(*roots)
                .scan()
                .use { scan ->
                    scan.getClassesWithAnnotation(RepoAnn::class.java)
                        .map { it.loadClass().kotlin as KClass<Any> }
                }

            classes
        }.thenCompose { classes ->
            val registrations = classes.map { type ->
                register(type).exceptionally { error ->
                    logger.error(
                        "Failed to register repository for {}",
                        type.simpleName,
                        error
                    )
                    null
                }
            }

            CompletableFuture.allOf(*registrations.toTypedArray())
                .thenApply {
                    registrations.mapNotNull { it.getNow(null) }
                }
        }
    }
}
