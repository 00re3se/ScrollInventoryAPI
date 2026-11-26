package dev.reese.scrollinventoryapi.datapack;

import io.papermc.paper.datapack.DatapackRegistrar;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import org.jetbrains.annotations.NotNull;

public final class ScrollInventoryDatapack {

    private static final String RESOURCE_PATH = "/scrollinventoryapi/datapack";
    private static final String DATAPACK_ID = "bundles_tag";

    private ScrollInventoryDatapack() {
    }

    public static void register(@NotNull BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.DATAPACK_DISCOVERY,
                event -> register(event.registrar()));
    }

    public static @NotNull String datapackName(@NotNull String pluginName) {
        return pluginName + "/" + DATAPACK_ID;
    }

    public static void register(@NotNull DatapackRegistrar registrar) {
        URL resource = ScrollInventoryDatapack.class.getResource(RESOURCE_PATH);
        if (resource == null) {
            throw new IllegalStateException("ScrollInventoryAPI datapack resources are missing from the classpath");
        }
        try {
            URI uri = resource.toURI();
            registrar.discoverPack(uri, DATAPACK_ID);
        } catch (URISyntaxException | IOException exception) {
            throw new RuntimeException("Failed to register the ScrollInventoryAPI datapack", exception);
        }
    }
}
