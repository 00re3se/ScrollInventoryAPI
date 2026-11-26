package dev.reese.scrollinventoryapi.internal;

import java.util.UUID;

record BundleSelection(UUID playerId, int slot, int selectedIndex) {
}
