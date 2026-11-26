package dev.reese.scrollinventoryapi.event;

import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface ScrollHandler {

    boolean onScroll(@NotNull ScrollContext context);
}
