package dev.reese.scrollinventoryapi.internal;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientSelectBundleItem;
import java.util.UUID;
import java.util.function.Consumer;

final class PacketEventsHook {

    private PacketEventsHook() {
    }

    static boolean isUsable() {
        try {
            return PacketEvents.getAPI() != null
                    && PacketEvents.getAPI().getServerManager().getVersion()
                            .isNewerThanOrEquals(ServerVersion.V_1_21_4);
        } catch (LinkageError | RuntimeException error) {
            return false;
        }
    }

    static Object install(Consumer<BundleSelection> consumer) {
        Listener listener = new Listener(consumer);
        PacketEvents.getAPI().getEventManager().registerListener(listener);
        return listener;
    }

    static void uninstall(Object handle) {
        if (handle instanceof Listener listener) {
            PacketEvents.getAPI().getEventManager().unregisterListener(listener);
        }
    }

    private static final class Listener extends PacketListenerAbstract {

        private final Consumer<BundleSelection> consumer;

        private Listener(Consumer<BundleSelection> consumer) {
            this.consumer = consumer;
        }

        @Override
        public void onPacketReceive(PacketReceiveEvent event) {
            if (event.getPacketType() != PacketType.Play.Client.SELECT_BUNDLE_ITEM) {
                return;
            }
            User user = event.getUser();
            if (user == null) {
                return;
            }
            WrapperPlayClientSelectBundleItem packet = new WrapperPlayClientSelectBundleItem(event);
            UUID playerId = user.getUUID();
            consumer.accept(new BundleSelection(playerId, packet.getSlotId(), packet.getSelectedItemIndex()));
        }
    }
}
