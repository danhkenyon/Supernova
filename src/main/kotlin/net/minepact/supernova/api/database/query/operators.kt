package net.minepact.supernova.api.database.query

import kotlin.reflect.KProperty1

infix fun <T : Any> EntityCondition<T>.and(other: EntityCondition<T>): EntityCondition<T> = EntityCondition.Junction(this, "AND", other)
infix fun <T : Any> EntityCondition<T>.or(other: EntityCondition<T>): EntityCondition<T> = EntityCondition.Junction(this, "OR", other)

infix fun <T : Any> KProperty1<T, *>.eq(value: Any?): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.EQUALS, value)
infix fun <T : Any> KProperty1<T, *>.notEquals(value: Any?): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.NOT_EQUALS, value)
infix fun <T : Any> KProperty1<T, *>.greaterThan(value: Any): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.GREATER_THAN, value)
infix fun <T : Any> KProperty1<T, *>.greaterOrEquals(value: Any): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.GREATER_OR_EQUALS, value)
infix fun <T : Any> KProperty1<T, *>.lessThan(value: Any): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.LESS_THAN, value)
infix fun <T : Any> KProperty1<T, *>.lessOrEquals(value: Any): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.LESS_OR_EQUALS, value)
infix fun <T : Any> KProperty1<T, *>.like(value: String): EntityCondition<T> = EntityCondition.Comparison(this, EntityOperator.LIKE, value)

fun <T : Any> KProperty1<T, *>.isNull(): EntityCondition<T> = EntityCondition.IsNull(this)
fun <T : Any> KProperty1<T, *>.isNotNull(): EntityCondition<T> = EntityCondition.IsNull(this, negated = true)
fun <T : Any> KProperty1<T, *>.inList(values: Collection<Any?>): EntityCondition<T> = EntityCondition.In(this, values)
fun <T : Any> KProperty1<T, *>.notInList(values: Collection<Any?>): EntityCondition<T> = EntityCondition.In(this, values, negated = true)
fun <T : Any> KProperty1<T, *>.between(lower: Any?, upper: Any?): EntityCondition<T> = EntityCondition.Between(this, lower, upper)