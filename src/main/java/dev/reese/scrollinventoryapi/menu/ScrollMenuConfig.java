package dev.reese.scrollinventoryapi.menu;

import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.jetbrains.annotations.NotNull;

public record ScrollMenuConfig(
        @NotNull Material carrier,
        int dummyCount,
        boolean hideEmptyTooltip,
        boolean hideContentsPreview
) {

    public static final int MIN_DUMMY_COUNT = 2;
    public static final int MAX_DUMMY_COUNT = 12;

    public ScrollMenuConfig {
        Objects.requireNonNull(carrier, "carrier");
        if (!carrier.isItem()) {
            throw new IllegalArgumentException("Carrier material must be an item: " + carrier);
        }
        if (dummyCount < MIN_DUMMY_COUNT || dummyCount > MAX_DUMMY_COUNT) {
            throw new IllegalArgumentException("dummyCount must be between " + MIN_DUMMY_COUNT + " and " + MAX_DUMMY_COUNT);
        }
    }

    public static @NotNull ScrollMenuConfig defaults() {
        return new ScrollMenuConfig(resolveCarrier(), 12, true, true);
    }

    private static @NotNull Material resolveCarrier() {
        Tag<Material> bundles = Bukkit.getTag(Tag.REGISTRY_ITEMS, NamespacedKey.minecraft("bundles"), Material.class);
        if (bundles != null && bundles.isTagged(Material.PAPER)) {
            return Material.PAPER;
        }
        return Material.BUNDLE;
    }
}
