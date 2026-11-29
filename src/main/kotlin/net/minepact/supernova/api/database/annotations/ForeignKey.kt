package net.minepact.supernova.api.database.annotations

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class ForeignKey(
    val table: String,
    val column: String = "id",
    val cascade: Boolean = false
)
