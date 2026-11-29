package net.minepact.supernova.api.database.example

import net.minepact.supernova.api.database.DatabaseItem

data class Permission(
    val name: String,
    val value: Boolean = true
) : DatabaseItem()
