package com.albumbridge.network;

import com.albumbridge.AlbumBridgeMod;
import com.tiviacz.travelersbackpack.attachment.AttachmentUtils;
import com.tiviacz.travelersbackpack.common.ServerActions;
import com.tiviacz.travelersbackpack.init.ModDataComponents;
import com.tiviacz.travelersbackpack.inventory.BackpackWrapper;
import com.tiviacz.travelersbackpack.inventory.menu.BackpackBaseMenu;
import com.tiviacz.travelersbackpack.item.upgrade.JukeboxUpgradeItem;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public record StopAlbumPayload(int upgradeSlot) implements CustomPacketPayload {
    public static final Type<StopAlbumPayload> TYPE = new Type<>(
            Identifier.fromNamespaceAndPath(AlbumBridgeMod.MOD_ID, "stop_album")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, StopAlbumPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            StopAlbumPayload::upgradeSlot,
            StopAlbumPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(StopAlbumPayload payload, ServerPlayNetworking.Context context) {
        context.server().execute(() -> {
            ServerPlayer player = context.player();
            int slot = payload.upgradeSlot();
            if (slot < 0) {
                return;
            }

            if (player.containerMenu instanceof BackpackBaseMenu menu
                    && menu.getWrapper().getOpenContext().isEquipped()) {
                stopIfJukebox(menu.getWrapper(), slot);
            } else if (AttachmentUtils.isWearingBackpack(player)) {
                BackpackWrapper wrapper = AttachmentUtils.getBackpackWrapper(player, AttachmentUtils.UPGRADES_ONLY.get());
                stopIfJukebox(wrapper, slot);
            }
        });
    }

    private static void stopIfJukebox(BackpackWrapper wrapper, int slot) {
        if (wrapper == null || slot < 0 || slot >= wrapper.getUpgrades().getSlots()) {
            return;
        }
        ItemStack upgradeStack = wrapper.getUpgrades().getStackInSlot(slot);
        if (upgradeStack.getItem() instanceof JukeboxUpgradeItem
                && upgradeStack.getOrDefault(ModDataComponents.IS_PLAYING, false)) {
            ServerActions.modifyUpgradeTab(wrapper, slot, false, ServerActions.PLAY_RECORD);
        }
    }
}
