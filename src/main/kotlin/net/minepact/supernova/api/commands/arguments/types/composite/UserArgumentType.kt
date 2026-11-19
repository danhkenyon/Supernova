package net.minepact.supernova.api.commands.arguments.types.composite

import net.minepact.supernova.api.commands.arguments.ArgumentContext
import net.minepact.supernova.api.commands.arguments.types.ArgumentType
import net.minepact.supernova.api.minecraft.player.User
import net.minepact.supernova.api.minecraft.player.UserRegistry

object UserArgumentType : ArgumentType<User> {
    override val name = "user"

    override fun parse(input: String, context: ArgumentContext): User? = UserRegistry.get(input)
    override fun complete(input: String, context: ArgumentContext) =
        UserRegistry.all()
            .map { it.username }
            .filter { it.startsWith(input, ignoreCase = true) }
}