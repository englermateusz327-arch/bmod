package com.bmod.modules;

import com.bmod.BModClient;
import net.minecraft.client.MinecraftClient;

/**
 * FreeLook – trzymaj klawisz (domyślnie ALT) żeby rozglądać się
 * bez obracania postaci. Można też zablokować na toggle.
 */
public class FreeLookModule {

    private boolean locked = false;   // toggle lock
    private boolean holding = false;  // hold key

    // Zapisane kąty postaci podczas freelook
    public float savedYaw   = 0f;
    public float savedPitch = 0f;
    public boolean active   = false;

    public FreeLookModule() {
        this.locked = BModClient.config.freeLookEnabled;
    }

    public void tick(MinecraftClient client) {
        if (client.player == null) return;

        boolean holdKey = BModClient.keyHoldFreeLook.isPressed();
        boolean shouldBeActive = locked || holdKey;

        if (shouldBeActive && !active) {
            // Start freelook - save current rotation
            savedYaw   = client.player.getYaw();
            savedPitch = client.player.getPitch();
            active = true;
        } else if (!shouldBeActive && active) {
            // End freelook - restore rotation
            client.player.setYaw(savedYaw);
            client.player.setPitch(savedPitch);
            active = false;
        }
    }

    public void toggleLock() {
        locked = !locked;
        BModClient.config.freeLookEnabled = locked;
        BModClient.config.save();
    }

    public boolean isLocked()  { return locked; }
    public boolean isActive()  { return active; }
}
