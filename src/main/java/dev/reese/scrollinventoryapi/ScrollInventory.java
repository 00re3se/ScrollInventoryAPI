package dev.reese.scrollinventoryapi;

import dev.reese.scrollinventoryapi.event.ScrollHandler;
import dev.reese.scrollinventoryapi.internal.ScrollCore;
import java.util.Objects;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public final class ScrollInventory {

    private ScrollInventory() {
    }

    public static boolean init(@NotNull Plugin plugin) {
        Objects.requireNonNull(plugin, "plugin");
        return ScrollCore.init(plugin);
    }

    public static void shutdown() {
        ScrollCore.shutdown();
    }

    public static boolean isSupported() {
        return ScrollCore.isSupported();
    }

    public static void register(@NotNull Inventory inventory, @NotNull ScrollHandler handler) {
        Objects.requireNonNull(inventory, "inventory");
        Objects.requireNonNull(handler, "handler");
        ScrollCore.register(inventory, handler);
    }

    public static void unregister(@NotNull Inventory inventory) {
        Objects.requireNonNull(inventory, "inventory");
        ScrollCore.unregister(inventory);
    }
}
