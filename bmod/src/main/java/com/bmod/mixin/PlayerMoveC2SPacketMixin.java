package com.bmod.mixin;

import com.bmod.BModClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

@Mixin(ClientPlayerInteractionManager.class)
public class PlayerMoveC2SPacketMixin {

    @Inject(method = "interactBlock", at = @At("HEAD"))
    private void onInteractBlock(net.minecraft.client.network.ClientPlayerEntity player,
                                  Hand hand, BlockHitResult hitResult,
                                  CallbackInfoReturnable<ActionResult> cir) {
        if (BModClient.fastPlace != null && BModClient.fastPlace.isEnabled()) {
            // Reset item use cooldown before block placement
            player.itemUseTimeLeft = 0;
        }
    }
}
