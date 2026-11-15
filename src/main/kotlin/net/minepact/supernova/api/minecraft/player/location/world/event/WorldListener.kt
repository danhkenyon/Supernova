package net.minepact.supernova.api.minecraft.player.location.world.event

import net.minepact.supernova.api.events.EventListener
import net.minepact.supernova.api.events.Subscribe
import net.minepact.supernova.api.minecraft.player.location.world.WorldRegistry
import org.bukkit.event.world.WorldLoadEvent
import org.bukkit.event.world.WorldUnloadEvent

class WorldListener : EventListener {

    @Subscribe
    fun onWorldLoad(event: WorldLoadEvent) {
        val world = WorldRegistry.register(event.world)
        if (world.managed) world.applyData()
    }

    @Subscribe
    fun onWorldUnload(event: WorldUnloadEvent) {
        val world = WorldRegistry.get(event.world.uid) ?: return
        if (!world.managed) WorldRegistry.unregister(world)

    }
}