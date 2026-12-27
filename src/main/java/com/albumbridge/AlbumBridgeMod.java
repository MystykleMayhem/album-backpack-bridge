package com.albumbridge;

import com.albumbridge.network.StopAlbumPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AlbumBridgeMod implements ModInitializer {
    public static final String MOD_ID = "album_backpack_bridge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(StopAlbumPayload.TYPE, StopAlbumPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(StopAlbumPayload.TYPE, StopAlbumPayload::handle);
        LOGGER.info("Album Backpack Bridge initialized.");
    }
}
