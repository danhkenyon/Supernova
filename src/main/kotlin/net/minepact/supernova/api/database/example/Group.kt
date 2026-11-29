package net.minepact.supernova.api.database.example

import net.minepact.supernova.api.database.annotations.NotNull
import net.minepact.supernova.api.database.annotations.Nullable
import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import net.minepact.supernova.api.database.annotations.Unique
import net.minepact.supernova.api.database.example.repositories.GroupRepository
import java.util.UUID

@Repository("groups")
data class Group(
    @PrimaryKey var uuid: UUID = UUID.randomUUID(),
    @Unique var name: String,
    @Nullable var displayName: String = name,
    @Nullable var prefix: String = "",
    @Nullable var suffix: String = "",
    @NotNull var weight: Int = 0,
    @Nullable var discordRoleId: Long = 0L,
    @NotNull var metadata: Map<String, Any?> = mapOf()
) {
    companion object {
        fun create(
            name: String,
            displayName: String? = null,
            prefix: String? = null,
            suffix: String? = null,
            weight: Int = 0,
            discordRoleId: Long? = null,
            metadata: Map<String, Any?>? = null
        ): Group {
            val g = Group(
                name = name,
                displayName = displayName ?: name,
                prefix = prefix ?: "",
                suffix = suffix ?: "",
                weight = weight,
                discordRoleId = discordRoleId ?: 0L,
                metadata = metadata ?: mapOf()
            )

            GroupRepository.insert(g)
            return g
        }
    }
}