package net.minepact.supernova.core.hub

import net.minepact.supernova.api.items.ItemBuilder
import net.minepact.supernova.api.menus.Menu
import net.minepact.supernova.api.menus.MenuContext
import net.minepact.supernova.api.menus.MenuLayout
import org.bukkit.Material

class ServerSelectorMenu : Menu() {
    override val id = "server_selector"
    override val title = "Server Selector"
    override val rows = 3

    override fun build(
        context: MenuContext,
        layout: MenuLayout
    ) {
        val player = context.user

        layout.fill(ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).id("fill_pane").name(" ").build())

        layout.set(
            slot = 13,
            item = ItemBuilder(Material.SHULKER_BOX)
                .id("box_button")
                .name("<g:#f59f37:#b437f5><bold>Box PvP</bold></g>")
                .build(),
            action = {
                player.transferServer("box")
            }
        )
    }
}