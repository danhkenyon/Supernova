package net.minepact.supernova.api.database.example

enum class PermissionType {
    ASSIGNED, // directly assigned to the user
    INHERITED, // all inherited from groups and parent groups
    INHERITED_DIRECT, // all inherited from groups not including parent groups
    INHERITED_INDIRECT, // all inherited from parent groups not including groups
    ALL // all permissions
}