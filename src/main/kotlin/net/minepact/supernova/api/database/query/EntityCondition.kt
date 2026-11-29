package net.minepact.supernova.api.database.query

import kotlin.reflect.KProperty1

sealed interface EntityCondition<T : Any> {
    data class Comparison<T : Any>(
        val property: KProperty1<T, *>,
        val operator: EntityOperator,
        val value: Any?
    ) : EntityCondition<T>
    data class IsNull<T : Any>(
        val property: KProperty1<T, *>,
        val negated: Boolean = false
    ) : EntityCondition<T>
    data class In<T : Any>(
        val property: KProperty1<T, *>,
        val values: Collection<Any?>,
        val negated: Boolean = false
    ) : EntityCondition<T>
    data class Between<T : Any>(
        val property: KProperty1<T, *>,
        val lower: Any?,
        val upper: Any?
    ) : EntityCondition<T>
    data class Junction<T : Any>(
        val left: EntityCondition<T>,
        val operator: String,
        val right: EntityCondition<T>
    ) : EntityCondition<T>
}