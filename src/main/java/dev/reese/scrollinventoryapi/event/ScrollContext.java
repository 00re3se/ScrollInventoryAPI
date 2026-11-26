package dev.reese.scrollinventoryapi.event;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

public record ScrollContext(
        @NotNull Player player,
        @NotNull Inventory inventory,
        int slot,
        @NotNull ScrollDirection direction
) {
}
