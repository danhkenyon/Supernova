package net.minepact.supernova.api.database.annotations

@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class SecondaryKey(val name: String = "", val unique: Boolean = false)

