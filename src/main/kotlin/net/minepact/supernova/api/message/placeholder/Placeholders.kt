package net.minepact.supernova.api.message.placeholder

object Placeholders {
    fun register() {
        PlaceholderRegistry.register("player_uuid") { user -> user?.uuid.toString() }
        PlaceholderRegistry.register("player_name") { user -> user?.username ?: "Console" }
        PlaceholderRegistry.register("user_vanish") { user -> if (user!!.data.vanished) "True" else "False" }
        PlaceholderRegistry.register("user_vanish_col") { user -> if (user!!.data.vanished) "<green>True</green>" else "<red>False</red>" }
    }
}