package com.bmod;

import com.bmod.modules.*;
import com.bmod.waypoints.WaypointManager;
import com.bmod.widgets.WidgetRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class BModClient implements ClientModInitializer {

    public static AutoSprintModule autoSprint;
    public static FreeLookModule freeLook;
    public static ViewModelModule viewModel;
    public static FastPlaceModule fastPlace;
    public static WaypointManager waypointManager;
    public static WidgetRenderer widgetRenderer;
    public static BModConfig config;

    // Keybinds
    public static KeyBinding keyToggleAutoSprint;
    public static KeyBinding keyToggleFreeLook;
    public static KeyBinding keyToggleWidgets;
    public static KeyBinding keyAddWaypoint;
    public static KeyBinding keyOpenWaypoints;
    public static KeyBinding keyToggleViewModel;
    public static KeyBinding keyToggleFastPlace;
    public static KeyBinding keyHoldFreeLook;

    @Override
    public void onInitializeClient() {
        config = BModConfig.load();

        autoSprint   = new AutoSprintModule();
        freeLook     = new FreeLookModule();
        viewModel    = new ViewModelModule();
        fastPlace    = new FastPlaceModule();
        waypointManager = new WaypointManager();
        widgetRenderer  = new WidgetRenderer();

        registerKeybinds();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            handleKeybindPresses();
            autoSprint.tick(client);
            freeLook.tick(client);
            fastPlace.tick(client);
        });

        HudRenderCallback.EVENT.register((drawContext, tickDeltaManager) -> {
            widgetRenderer.render(drawContext);
            waypointManager.renderHud(drawContext);
        });

        System.out.println("[BMod] Loaded! Modules: AutoSprint, FreeLook, Widgets, Waypoints, ViewModel, FastPlace");
    }

    private void registerKeybinds() {
        String cat = "key.categories.bmod";

        keyToggleAutoSprint = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.autosprint", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        keyHoldFreeLook = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.freelook_hold", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, cat));

        keyToggleFreeLook = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.freelook_toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        keyToggleWidgets = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.widgets", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        keyAddWaypoint = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.waypoint_add", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        keyOpenWaypoints = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.waypoint_list", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        keyToggleViewModel = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.viewmodel", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));

        keyToggleFastPlace = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bmod.fastplace", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, cat));
    }

    private void handleKeybindPresses() {
        if (keyToggleAutoSprint.wasPressed()) {
            autoSprint.toggle();
            sendMessage("AutoSprint: " + (autoSprint.isEnabled() ? "§aWŁ" : "§cWYŁ"));
        }
        if (keyToggleFreeLook.wasPressed()) {
            freeLook.toggleLock();
            sendMessage("FreeLook: " + (freeLook.isLocked() ? "§aWŁ" : "§cWYŁ"));
        }
        if (keyToggleWidgets.wasPressed()) {
            widgetRenderer.toggle();
            sendMessage("Widgety: " + (widgetRenderer.isEnabled() ? "§aWŁ" : "§cWYŁ"));
        }
        if (keyAddWaypoint.wasPressed()) {
            waypointManager.addAtCurrentPos();
        }
        if (keyOpenWaypoints.wasPressed()) {
            net.minecraft.client.MinecraftClient.getInstance().setScreen(
                    new com.bmod.waypoints.WaypointScreen());
        }
        if (keyToggleViewModel.wasPressed()) {
            viewModel.toggle();
            sendMessage("ViewModel: " + (viewModel.isEnabled() ? "§aWŁ" : "§cWYŁ"));
        }
        if (keyToggleFastPlace.wasPressed()) {
            fastPlace.toggle();
            sendMessage("FastPlace: " + (fastPlace.isEnabled() ? "§aWŁ" : "§cWYŁ"));
        }
    }

    public static void sendMessage(String msg) {
        var client = net.minecraft.client.MinecraftClient.getInstance();
        if (client.player != null) {
            client.player.sendMessage(
                    net.minecraft.text.Text.literal("§8[§bBMod§8] §r" + msg), true);
        }
    }
}
