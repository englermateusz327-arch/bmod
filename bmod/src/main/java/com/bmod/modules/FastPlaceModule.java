package com.bmod.modules;

import com.bmod.BModClient;
import net.minecraft.client.MinecraftClient;

/**
 * FastPlace – usuwa cooldown między stawianiem bloków (itemUseCooldown = 0).
 * Używany przez PlayerMoveC2SPacketMixin / ClientPlayerEntityMixin.
 */
public class FastPlaceModule {

    private boolean enabled;

    public FastPlaceModule() {
        this.enabled = BModClient.config.fastPlaceEnabled;
    }

    public void tick(MinecraftClient client) {
        if (!enabled || client.player == null) return;
        // Reset item use cooldown every tick so blocks can be placed instantly
        client.player.itemUseTimeLeft = 0;
    }

    public void toggle() {
        enabled = !enabled;
        BModClient.config.fastPlaceEnabled = enabled;
        BModClient.config.save();
    }

    public boolean isEnabled() { return enabled; }
}
