package com.albumbridge.mixin;

import com.albumbridge.AlbumBridgeHelper;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxUpgrade$2")
public abstract class JukeboxUpgradeDiskHandlerMixin {
    @Inject(method = "isItemValid(ILnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void albumbridge$allowAlbumInJukeboxSlot(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (AlbumBridgeHelper.isAlbum(stack)) {
            cir.setReturnValue(true);
        }
    }
}
