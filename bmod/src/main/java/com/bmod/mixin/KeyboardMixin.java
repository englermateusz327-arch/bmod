package com.bmod.mixin;

import com.bmod.BModClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class KeyboardMixin {

    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void onUpdateMouse(CallbackInfo ci) {
        var fl = BModClient.freeLook;
        if (fl != null && fl.isActive()) {
            // Cancel normal mouse look – camera rotates freely
            // but player body stays at savedYaw/savedPitch (handled in ClientPlayerEntityMixin)
            // We do NOT cancel – we let the camera move, just freeze the body.
        }
    }
}
