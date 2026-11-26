package dev.reese.scrollinventoryapi.internal;

import dev.reese.scrollinventoryapi.event.ScrollContext;
import dev.reese.scrollinventoryapi.event.ScrollDirection;
import dev.reese.scrollinventoryapi.event.ScrollHandler;
import dev.reese.scrollinventoryapi.event.ScrollableInventory;
import dev.reese.scrollinventoryapi.menu.ScrollMenu;
import dev.reese.scrollinventoryapi.menu.ScrollMenuConfig;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ScrollCore {

    private static final Map<Inventory, ScrollHandler> HANDLERS = Collections.synchronizedMap(new IdentityHashMap<>());
    private static final ScrollSessionStore SESSIONS = new ScrollSessionStore();

    private static Plugin plugin;
    private static Object packetHook;
    private static boolean initialized;

    private ScrollCore() {
    }

    public static synchronized boolean init(@NotNull Plugin plugin) {
        if (initialized) {
            return true;
        }
        try {
            if (!PacketEventsHook.isUsable()) {
                return false;
            }
        } catch (LinkageError error) {
            // PacketEvents is missing, so even the availability check cannot be linked.
            return false;
        }

        ScrollCore.plugin = plugin;
        try {
            packetHook = PacketEventsHook.install(ScrollCore::handleSelection);
        } catch (LinkageError | RuntimeException error) {
            packetHook = null;
            ScrollCore.plugin = null;
            return false;
        }

        Bukkit.getPluginManager().registerEvents(new ScrollBukkitListener(), plugin);
        initialized = true;
        return true;
    }

    public static synchronized void shutdown() {
        if (packetHook != null) {
            try {
                PacketEventsHook.uninstall(packetHook);
            } catch (LinkageError | RuntimeException ignored) {
                // PacketEvents may already be disabled.
            }
            packetHook = null;
        }
        HANDLERS.clear();
        SESSIONS.clearAll();
        plugin = null;
        initialized = false;
    }

    public static boolean isSupported() {
        try {
            return PacketEventsHook.isUsable();
        } catch (LinkageError error) {
            return false;
        }
    }

    public static void register(@NotNull Inventory inventory, @NotNull ScrollHandler handler) {
        HANDLERS.put(inventory, handler);
    }

    public static void unregister(@NotNull Inventory inventory) {
        HANDLERS.remove(inventory);
    }

    static boolean isHandled(@NotNull Inventory inventory) {
        if (inventory.getHolder(false) instanceof ScrollableInventory) {
            return true;
        }
        return HANDLERS.containsKey(inventory);
    }

    static void clearSession(@NotNull UUID playerId) {
        SESSIONS.clear(playerId);
    }

    private static @Nullable ScrollHandler handlerFor(@NotNull Inventory inventory) {
        InventoryHolder holder = inventory.getHolder(false);
        if (holder instanceof ScrollableInventory scrollable) {
            return scrollable.getScrollHandler();
        }
        return HANDLERS.get(inventory);
    }

    private static void handleSelection(@NotNull BundleSelection selection) {
        if (!initialized || plugin == null) {
            return;
        }
        Bukkit.getScheduler().runTask(plugin, () -> {
            Player player = Bukkit.getPlayer(selection.playerId());
            if (player == null) {
                SESSIONS.clear(selection.playerId());
                return;
            }
            handleSelectionSync(player, selection.slot(), selection.selectedIndex());
        });
    }

    private static void handleSelectionSync(@NotNull Player player, int slot, int selectedIndex) {
        if (!player.isOnline()) {
            SESSIONS.clear(player.getUniqueId());
            return;
        }

        Inventory top = player.getOpenInventory().getTopInventory();
        if (slot < 0 || slot >= top.getSize()) {
            return;
        }

        ItemStack item = top.getItem(slot);
        if (!ScrollMenu.isScrollable(item)) {
            return;
        }

        ScrollHandler handler = handlerFor(top);
        if (handler == null) {
            return;
        }

        int count = ScrollMenu.dummyCount(item);
        if (count < ScrollMenuConfig.MIN_DUMMY_COUNT) {
            return;
        }

        UUID playerId = player.getUniqueId();
        ScrollDirection direction = SESSIONS.resolve(playerId, selectedIndex, count);
        if (direction == null) {
            return;
        }

        boolean viewChanged = handler.onScroll(new ScrollContext(player, top, slot, direction));
        if (viewChanged) {
            SESSIONS.markViewChanged(playerId);
        }
    }
}
