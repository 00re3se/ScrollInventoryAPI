package dev.reese.scrollinventoryapi.event;

import org.jetbrains.annotations.NotNull;

public interface ScrollableInventory {

    @NotNull ScrollHandler getScrollHandler();
}
