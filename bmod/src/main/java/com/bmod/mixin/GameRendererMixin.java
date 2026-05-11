package com.bmod.mixin;

import com.bmod.BModClient;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "renderHand", at = @At("HEAD"))
    private void onRenderHand(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        var vm = BModClient.viewModel;
        if (vm == null || !vm.isEnabled()) return;
        // Apply main hand offset
        matrices.translate(vm.mainX, vm.mainY, vm.mainZ);
    }
}
