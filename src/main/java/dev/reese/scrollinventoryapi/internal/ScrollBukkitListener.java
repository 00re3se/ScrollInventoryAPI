package dev.reese.scrollinventoryapi.internal;

import dev.reese.scrollinventoryapi.menu.ScrollMenu;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

final class ScrollBukkitListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!ScrollCore.isHandled(event.getInventory())) {
            return;
        }
        ItemStack current = event.getCurrentItem();
        if (current != null && ScrollMenu.isScrollable(current)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!ScrollCore.isHandled(event.getInventory())) {
            return;
        }
        for (int slot : event.getRawSlots()) {
            if (slot >= event.getInventory().getSize()) {
                continue;
            }
            ItemStack item = event.getInventory().getItem(slot);
            if (item != null && ScrollMenu.isScrollable(item)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        ScrollCore.unregister(event.getInventory());
        ScrollCore.clearSession(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        ScrollCore.clearSession(event.getPlayer().getUniqueId());
    }
}
