package net.minepact.supernova.api.database.annotations

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class Index(val name: String = "")

