package com.albumbridge.mixin.client;

import com.albumbridge.AlbumBridgeHelper;
import com.albumbridge.client.BackpackAlbumPlayer;
import com.tiviacz.travelersbackpack.client.screens.BackpackScreen;
import com.tiviacz.travelersbackpack.client.screens.widgets.UpgradeWidgetBase;
import com.tiviacz.travelersbackpack.inventory.upgrades.Point;
import com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxUpgrade;
import com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxWidget;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(JukeboxWidget.class)
public abstract class JukeboxWidgetMixin extends UpgradeWidgetBase<JukeboxUpgrade> {
    protected JukeboxWidgetMixin(BackpackScreen screen, JukeboxUpgrade upgrade, Point pos, Point tabUv, String tooltip) {
        super(screen, upgrade, pos, tabUv, tooltip);
    }

    @Inject(method = "playDiscToPlayer(ILnet/minecraft/world/item/JukeboxSong;)V", at = @At("HEAD"), cancellable = true)
    private void albumbridge$playAlbum(int entityId, JukeboxSong song, CallbackInfo ci) {
        BackpackAlbumPlayer.INSTANCE.stop(false);
        if (song == null) {
            ItemStack stack = this.upgrade.diskHandler.getStackInSlot(0);
            if (AlbumBridgeHelper.isAlbum(stack)) {
                BackpackAlbumPlayer.INSTANCE.start(entityId, this.dataHolderSlot, stack);
                ci.cancel();
            }
        }
    }

    @Inject(method = "stopDisc(Lnet/minecraft/world/item/JukeboxSong;)V", at = @At("HEAD"))
    private void albumbridge$stopAlbum(JukeboxSong song, CallbackInfo ci) {
        BackpackAlbumPlayer.INSTANCE.stop(false);
    }
}
