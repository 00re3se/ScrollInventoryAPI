package dev.reese.scrollinventoryapi.internal;

import dev.reese.scrollinventoryapi.event.ScrollDirection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

final class ScrollSessionStore {

    private final Map<UUID, Snapshot> snapshots = new ConcurrentHashMap<>();

    @Nullable
    ScrollDirection resolve(@NotNull UUID playerId, int selectedIndex, int count) {
        Snapshot previous = snapshots.put(playerId, new Snapshot(selectedIndex, false));
        int delta;
        if (previous == null) {
            delta = deltaFor(-1, selectedIndex, count);
        } else if (previous.viewChanged()) {
            delta = deltaFor(-1, selectedIndex, count);
            if (delta == 0) {
                delta = deltaFor(previous.index(), selectedIndex, count);
            }
        } else {
            delta = deltaFor(previous.index(), selectedIndex, count);
            if (delta == 0) {
                delta = deltaFor(-1, selectedIndex, count);
            }
        }
        return delta == 0 ? null : ScrollDirection.fromStep(delta);
    }

    void markViewChanged(@NotNull UUID playerId) {
        snapshots.computeIfPresent(playerId, (key, snapshot) -> new Snapshot(snapshot.index(), true));
    }

    void clear(@NotNull UUID playerId) {
        snapshots.remove(playerId);
    }

    void clearAll() {
        snapshots.clear();
    }

    private static int deltaFor(int from, int to, int count) {
        if (to == wrapped(from, 1, count)) {
            return 1;
        }
        if (to == wrapped(from, -1, count)) {
            return -1;
        }
        return 0;
    }

    private static int wrapped(int from, int direction, int count) {
        int index = Math.max(-1, from + direction);
        return index < 0 ? index + count : index % count;
    }

    private record Snapshot(int index, boolean viewChanged) {
    }
}
