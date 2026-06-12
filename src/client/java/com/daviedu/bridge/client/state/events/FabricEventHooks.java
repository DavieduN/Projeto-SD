package com.daviedu.bridge.client.state.events;

import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.gui.screen.Screen;

public class FabricEventHooks {

    private static boolean wasDead = false;
    private static float lastHealth = -1;
    private static Screen lastScreen = null;

    public static void register() {

        // 1. CHAT & ACTION BAR (Already Built)
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            JsonObject data = new JsonObject();
            data.addProperty("text", message.getString());
            if (overlay) EventDispatcher.dispatch("action_bar_update", data);
            else EventDispatcher.dispatch("system_message", data);
        });

        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            JsonObject data = new JsonObject();
            data.addProperty("text", message.getString());
            if (sender != null) {
                data.addProperty("sender_name", sender.name());
            }
            EventDispatcher.dispatch("player_chat", data);
        });

        // 2. THE TICK MONITOR (Death, Damage, and Screens)
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                wasDead = false;
                lastHealth = -1;
                return;
            }

            // A. Death Tracking
            boolean isDead = client.player.isDead();
            if (isDead && !wasDead) EventDispatcher.dispatch("player_died", new JsonObject());
            else if (!isDead && wasDead) EventDispatcher.dispatch("player_respawned", new JsonObject());
            wasDead = isDead;

            // B. Damage Tracking
            float currentHealth = client.player.getHealth();
            if (lastHealth != -1 && currentHealth < lastHealth) {
                JsonObject dmgData = new JsonObject();
                dmgData.addProperty("amount_lost", lastHealth - currentHealth);
                dmgData.addProperty("current_health", currentHealth);
                EventDispatcher.dispatch("player_damaged", dmgData);
            }
            lastHealth = currentHealth;

            // C. Screen/GUI Tracking
            Screen currentScreen = client.currentScreen;
            if (currentScreen != lastScreen) {
                if (currentScreen == null) {
                    EventDispatcher.dispatch("screen_closed", new JsonObject());
                } else {
                    JsonObject screenData = new JsonObject();
                    screenData.addProperty("title", currentScreen.getTitle().getString());
                    screenData.addProperty("class_name", currentScreen.getClass().getSimpleName());
                    EventDispatcher.dispatch("screen_opened", screenData);
                }
                lastScreen = currentScreen;
            }
        });
    }
}