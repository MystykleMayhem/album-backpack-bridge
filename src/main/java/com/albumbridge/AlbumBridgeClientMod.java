package com.albumbridge;

import com.albumbridge.client.BackpackAlbumPlayer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public class AlbumBridgeClientMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> BackpackAlbumPlayer.INSTANCE.tick());
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> BackpackAlbumPlayer.INSTANCE.stop(false));
    }
}
