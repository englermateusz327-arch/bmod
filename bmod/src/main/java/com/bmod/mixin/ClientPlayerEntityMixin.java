package com.bmod.mixin;

import com.bmod.BModClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {

    @Shadow public Input input;

    @Inject(method = "tick", at = @At("POST"))
    private void onTick(CallbackInfo ci) {
        ClientPlayerEntity self = (ClientPlayerEntity)(Object)this;
        var fl = BModClient.freeLook;
        if (fl != null && fl.isActive()) {
            // Restore saved yaw/pitch so player body doesn't rotate with camera
            self.setYaw(fl.savedYaw);
            self.setPitch(fl.savedPitch);
        }
    }
}
