package net.minepact.supernova.api.database.example

import net.minepact.supernova.api.database.annotations.PrimaryKey
import net.minepact.supernova.api.database.annotations.Repository
import net.minepact.supernova.api.database.annotations.Unique
import net.minepact.supernova.api.database.annotations.SecondaryKey
import net.minepact.supernova.api.database.example.repositories.GroupParentRepository
import net.minepact.supernova.api.database.example.repositories.GroupPermissionStateRepository
import net.minepact.supernova.api.database.example.repositories.GroupRepository
import net.minepact.supernova.api.database.example.repositories.GroupStateRepository
import net.minepact.supernova.api.database.example.repositories.PermissionStateRepository
import net.minepact.supernova.api.database.example.repositories.PlayerRepository
import net.minepact.supernova.api.database.example.server.Server
import net.minepact.supernova.api.database.example.state.GroupPermissionState
import java.util.UUID
import net.minepact.supernova.api.database.example.state.GroupState
import net.minepact.supernova.api.database.example.state.PermissionState

@Repository("players")
data class Player(
    @PrimaryKey var uuid: UUID = UUID.randomUUID(),
    @Unique @SecondaryKey(name = "idx_players_name", unique = true) var name: String,
) {
    companion object {
        fun create(name: String): Player {
            val player = Player(name = name)
            PlayerRepository.insert(player)
            return player
        }
    }

    fun getPrefix(): String = getPrimaryGroup().prefix
    fun getSuffix(): String = getPrimaryGroup().suffix

    fun getPrimaryGroup(scope: Scope = Scope.ALL): Group {
        return getGroups(scope).toSortedSet { g1, g2 -> g2.weight.compareTo(g1.weight) }.first()
    }
    fun getGroups(scope: Scope = Scope.ALL): List<Group> {
        val groupStates: List<GroupState> = getGroupStates(scope)
        if (groupStates.isEmpty()) {
            throw IllegalArgumentException("A player must have at least one group state.")
        }

        return groupStates.map { GroupRepository.getByUUID(it.groupId) }
    }
    fun addGroup(group: Group, scope: Scope = Scope.GLOBAL) {
        if (scope == Scope.ALL) {
            throw IllegalStateException("A group must either be for the global state or a local state. Not ALL.")
        }

        addGroupState(GroupState(
            userId = uuid,
            serverId = resolveServerId(scope),
            groupId = group.uuid
        ))
    }
    fun removeGroup(group: Group) {
        val groupState = getGroupStates().firstOrNull { it.groupId == group.uuid }
            ?: throw IllegalArgumentException("The player does not have the specified group.")

        removeGroupState(groupState)
    }

    fun getPermissions(scope: Scope = Scope.ALL, type: PermissionType): List<Permission> {
        return when (type) {
            PermissionType.ASSIGNED -> getAssignedPermissions(scope)
            PermissionType.INHERITED -> getInheritedPermissions(scope)
            PermissionType.INHERITED_DIRECT -> getDirectInheritedPermissions(scope)
            PermissionType.INHERITED_INDIRECT -> getIndirectInheritedPermissions(scope)
            PermissionType.ALL -> getAssignedPermissions(scope) + getInheritedPermissions(scope)
        }
    }
    fun getEffectivePermissionNodes(): List<String> {
        return getPermissions(type = PermissionType.ALL).filter { it.value }.map { it.name }
    }
    fun addPermission(permission: Permission, scope: Scope = Scope.GLOBAL) {
        addPermissionState(PermissionState(
            userId = uuid,
            serverId = resolveServerId(scope),
            permission = permission.name,
            value = permission.value
        ))
    }
    fun removePermission(permission: Permission) {
        val permState: PermissionState = getPermissionStates().firstOrNull { it.permission == permission.name }
            ?: throw IllegalArgumentException("The player does not have the specified permission.")

        removePermissionState(permState)
    }

    fun hasPermission(permissionNode: String, scope: Scope = Scope.ALL): Boolean {
        val effectivePermissions = getPermissions(scope, PermissionType.ALL)
        val nodeParts = permissionNode.split(".")
        for (i in nodeParts.indices) {
            val nodeToCheck = nodeParts.subList(0, nodeParts.size - i).joinToString(".") + if (i > 0) ".*" else ""
            val perm = effectivePermissions.firstOrNull { it.name == nodeToCheck }
            if (perm != null) {
                return perm.value
            }
        }
        return false
    }
    fun hasPermission(permission: Permission, scope: Scope = Scope.ALL): Boolean {
        return hasPermission(permission.name, scope)
    }

    private fun getAssignedPermissions(scope: Scope = Scope.ALL): List<Permission> {
        return getPermissionStates(scope)
            .filter { it.serverId == resolveServerId(scope) }
            .map { Permission(it.permission, it.value) }
    }
    private fun getInheritedPermissions(scope: Scope = Scope.ALL): List<Permission> {
        return getDirectInheritedPermissions(scope) + getIndirectInheritedPermissions(scope)
    }
    private fun getDirectInheritedPermissions(scope: Scope = Scope.ALL): List<Permission> {
        val groupStates: List<GroupState> = getGroupStates(scope)
        if (groupStates.isEmpty()) {
            throw IllegalArgumentException("A player must have at least one group state.")
        }

        val groupPermissionStates: MutableList<GroupPermissionState> = mutableListOf()

        groupStates.map { GroupPermissionStateRepository.getByGroup(it.groupId) }
            .flatten()
            .forEach { groupPermissionStates += it }

        return groupPermissionStates.map { Permission(it.permission, it.value) }
    }
    private fun getIndirectInheritedPermissions(scope: Scope = Scope.ALL): List<Permission> {
        val groupStates: List<GroupState> = getGroupStates(scope)
        if (groupStates.isEmpty()) {
            throw IllegalArgumentException("A player must have at least one group state.")
        }

        val groupPermissionStates: MutableList<GroupPermissionState> = mutableListOf()

        groupStates.map { GroupParentRepository.getByGroupId(it.groupId) }
            .flatten()
            .map { GroupStateRepository.getByGroupId(it.parentGroupId) }
            .flatten()
            .map { GroupPermissionStateRepository.getByGroup(it.groupId) }
            .flatten()
            .forEach { groupPermissionStates += it }

        return groupPermissionStates.map { Permission(it.permission, it.value) }
    }

    private fun getGroupStates(scope: Scope = Scope.ALL): List<GroupState> {
        return when (scope) {
            Scope.LOCAL, Scope.GLOBAL -> GroupStateRepository.getByPlayer(this).filter { it.serverId == resolveServerId(scope) }
            Scope.ALL -> GroupStateRepository.getByPlayer(this)
        }
    }
    private fun addGroupState(state: GroupState) {
        GroupStateRepository.insert(state)
    }
    private fun removeGroupState(state: GroupState) {
        GroupStateRepository.deleteFrom(state).join()
    }

    private fun getPermissionStates(scope: Scope = Scope.ALL): List<PermissionState> {
        return when (scope) {
            Scope.LOCAL, Scope.GLOBAL -> PermissionStateRepository.getByPlayer(this).filter { it.serverId == resolveServerId(scope) }
            Scope.ALL -> PermissionStateRepository.getByPlayer(this)
        }
    }
    private fun addPermissionState(state: PermissionState) {
        PermissionStateRepository.insert(state)
    }
    private fun removePermissionState(state: PermissionState) {
        PermissionStateRepository.deleteFrom(state).join()
    }

    private fun resolveServerId(scope: Scope): UUID {
        return when (scope) {
            Scope.LOCAL -> Server.ALTERNATE.uuid
            Scope.GLOBAL -> UUID(0L, 0L)
            Scope.ALL -> throw IllegalArgumentException("Scope.ALL cannot have a single ID, as it contains all IDs.")
        }
    }
}