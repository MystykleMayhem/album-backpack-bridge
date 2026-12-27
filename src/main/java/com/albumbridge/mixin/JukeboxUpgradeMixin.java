package com.albumbridge.mixin;

import com.albumbridge.AlbumBridgeHelper;
import com.tiviacz.travelersbackpack.inventory.handler.ItemStackHandler;
import com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxUpgrade;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(JukeboxUpgrade.class)
public abstract class JukeboxUpgradeMixin {
    @Shadow
    public ItemStackHandler diskHandler;

    @Inject(method = "canPlayRecord()Z", at = @At("RETURN"), cancellable = true)
    private void albumbridge$requireNonEmptyAlbum(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        ItemStack stack = this.diskHandler.getStackInSlot(0);
        if (AlbumBridgeHelper.isAlbum(stack) && !AlbumBridgeHelper.hasPlayableSong(stack)) {
            cir.setReturnValue(false);
        }
    }
}
