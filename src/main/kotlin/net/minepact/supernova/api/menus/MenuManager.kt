package net.minepact.supernova.api.menus

import net.minepact.supernova.api.player.User
import java.util.*

object MenuManager {
    private val menus = mutableMapOf<String, Menu>()
    private val active = mutableMapOf<UUID, MenuContext>()
    private val renderer = MenuRenderer()

    fun register(menu: Menu) {
        menu.validate()
        require(!menus.containsKey(menu.id)) { "Menu '${menu.id}' is already registered" }

        menus[menu.id] = menu
    }
    fun unregister(id: String) {
        menus.remove(id)
        active.values
            .filter { it.menu.id == id }
            .toList()
            .forEach { close(it.user) }
    }

    fun get(id: String): Menu? = menus[id]

    fun open(player: User, id: String) {
        val menu = menus[id] ?: error("Menu '$id' is not registered")
        open(player, menu)
    }

    fun open(player: User, menu: Menu) {
        menu.validate()
        close(player)

        val context = MenuContext(player, menu)
        active[player.uuid] = context

        val holder = renderer.render(context)
        player.asBukkitPlayer()!!.openInventory(holder.inventory)

        context.isOpen = true
        menu.onOpen(context)
    }

    fun refresh(player: User) {
        val context = active[player.uuid] ?: return
        if (!context.isOpen) return

        val holder = renderer.render(context)
        player.asBukkitPlayer()!!.openInventory(holder.inventory)
    }

    fun close(player: User) {
        val context = active.remove(player.uuid) ?: return

        context.isOpen = false

        context.menu.onClose(context)
        player.asBukkitPlayer()!!.closeInventory()

        context.menu.onDestroy(context)
        context.clear()
    }
    fun shutdown() {
        active.values.toList().forEach { close(it.user) }
        menus.clear()
    }

    fun handleInventoryClose(player: User, holder: MenuHolder) {
        val context = active[player.uuid] ?: return

        if (context !== holder.context) return

        active.remove(player.uuid)
        context.isOpen = false

        context.menu.onClose(context)
        context.menu.onDestroy(context)
        context.clear()
    }

    fun getContext(player: User): MenuContext? = active[player.uuid]
    fun isInMenu(player: User): Boolean = active.containsKey(player.uuid)
}