package dev.reese.scrollinventoryapi.menu;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.BundleContents;
import java.util.ArrayList;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ScrollMenu {

    private static final NamespacedKey DUMMY_KEY = new NamespacedKey("scrollinventoryapi", "menu_dummy");
    private static final Key EMPTY_MODEL = Key.key("minecraft", "air");

    private ScrollMenu() {
    }

    public static @NotNull ItemStack createScrollable(@NotNull ItemStack base) {
        return createScrollable(base, ScrollMenuConfig.defaults());
    }

    public static @NotNull ItemStack createScrollable(@NotNull ItemStack base, @NotNull ScrollMenuConfig config) {
        if (base.isEmpty()) {
            return ItemStack.empty();
        }

        ItemStack item = base.withType(config.carrier());
        item.setData(DataComponentTypes.ITEM_MODEL, modelOf(base));
        if (!base.hasData(DataComponentTypes.CUSTOM_NAME) && !base.hasData(DataComponentTypes.ITEM_NAME)) {
            item.setData(DataComponentTypes.ITEM_NAME, Component.translatable(base.translationKey()));
        }
        if (config.hideContentsPreview()) {
            item.setData(DataComponentTypes.HIDE_ADDITIONAL_TOOLTIP);
        }
        item.setData(DataComponentTypes.BUNDLE_CONTENTS, dummyContents(config.dummyCount()));
        return item;
    }

    public static @NotNull ItemStack emptySlot() {
        return emptySlot(ScrollMenuConfig.defaults());
    }

    public static @NotNull ItemStack emptySlot(@NotNull ScrollMenuConfig config) {
        ItemStack base = ItemStack.of(config.carrier());
        base.setData(DataComponentTypes.ITEM_MODEL, EMPTY_MODEL);
        if (config.hideEmptyTooltip()) {
            base.setData(DataComponentTypes.HIDE_TOOLTIP);
        }
        return createScrollable(base, config);
    }

    public static boolean isScrollable(@Nullable ItemStack item) {
        if (item == null || item.isEmpty()) {
            return false;
        }
        List<ItemStack> contents = contentsOf(item);
        if (contents == null) {
            return false;
        }
        for (ItemStack content : contents) {
            if (content != null && content.getPersistentDataContainer().has(DUMMY_KEY)) {
                return true;
            }
        }
        return false;
    }

    public static int dummyCount(@Nullable ItemStack item) {
        if (item == null || item.isEmpty()) {
            return 0;
        }
        List<ItemStack> contents = contentsOf(item);
        return contents == null ? 0 : contents.size();
    }

    private static @Nullable List<ItemStack> contentsOf(ItemStack item) {
        BundleContents contents = item.getData(DataComponentTypes.BUNDLE_CONTENTS);
        return contents == null ? null : contents.contents();
    }

    private static Key modelOf(ItemStack base) {
        Key explicit = base.getData(DataComponentTypes.ITEM_MODEL);
        if (explicit != null) {
            return explicit;
        }
        Key defaultModel = base.getType().getDefaultData(DataComponentTypes.ITEM_MODEL);
        if (defaultModel != null) {
            return defaultModel;
        }
        NamespacedKey key = base.getType().getKey();
        return Key.key(key.getNamespace(), key.getKey());
    }

    private static BundleContents dummyContents(int count) {
        ItemStack dummy = createDummy();
        List<ItemStack> contents = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            contents.add(dummy.clone());
        }
        return BundleContents.bundleContents(contents);
    }

    private static ItemStack createDummy() {
        ItemStack dummy = ItemStack.of(Material.BARRIER);
        dummy.setData(DataComponentTypes.ITEM_NAME, Component.text("Scroll Menu Dummy", NamedTextColor.RED));
        dummy.editPersistentDataContainer(container -> container.set(DUMMY_KEY, PersistentDataType.BOOLEAN, true));
        return dummy;
    }
}
