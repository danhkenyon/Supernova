package net.minepact.supernova.api.database.query

enum class EntityOperator(val sql: String) {
    EQUALS("="),
    NOT_EQUALS("!="),
    GREATER_THAN(">"),
    GREATER_OR_EQUALS(">="),
    LESS_THAN("<"),
    LESS_OR_EQUALS("<="),
    LIKE("LIKE")
}