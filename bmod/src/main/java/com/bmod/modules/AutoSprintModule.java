package com.bmod.modules;

import com.bmod.BModClient;
import net.minecraft.client.MinecraftClient;

public class AutoSprintModule {

    private boolean enabled;

    public AutoSprintModule() {
        this.enabled = BModClient.config.autoSprintEnabled;
    }

    public void tick(MinecraftClient client) {
        if (!enabled || client.player == null) return;
        // Activate sprint when moving forward
        if (client.options.forwardKey.isPressed()) {
            client.player.setSprinting(true);
        }
    }

    public void toggle() {
        enabled = !enabled;
        BModClient.config.autoSprintEnabled = enabled;
        BModClient.config.save();
    }

    public boolean isEnabled() { return enabled; }
}
