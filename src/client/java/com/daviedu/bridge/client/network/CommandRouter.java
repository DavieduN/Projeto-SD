package com.daviedu.bridge.client.network;

import com.daviedu.bridge.client.state.events.EventDispatcher;
import com.daviedu.bridge.client.state.polling.PollingEngine;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class CommandRouter {

    public static void handle(String message) {
        try {
            JsonObject json = JsonParser.parseString(message).getAsJsonObject();
            if (!json.has("action")) return;

            String action = json.get("action").getAsString();

            switch (action) {
                case "subscribe_polling":
                    handlePollingSubscriptions(json, true);
                    break;
                case "unsubscribe_polling":
                    handlePollingSubscriptions(json, false);
                    break;
                case "subscribe_events":
                    handleEventSubscriptions(json, true);
                    break;
                case "unsubscribe_events":
                    handleEventSubscriptions(json, false);
                    break;
                default:
                    System.out.println("[Bridge] Unknown action: " + action);
            }
        } catch (Exception e) {
            System.out.println("[Bridge] Failed to route command: " + e.getMessage());
        }
    }

    private static void handlePollingSubscriptions(JsonObject json, boolean isSubscribing) {
        if (!json.has("modules")) return;
        for (JsonElement element : json.getAsJsonArray("modules")) {
            if (isSubscribing) PollingEngine.subscribe(element.getAsString());
            else PollingEngine.unsubscribe(element.getAsString());
        }
    }

    private static void handleEventSubscriptions(JsonObject json, boolean isSubscribing) {
        if (!json.has("events")) return;
        for (JsonElement element : json.getAsJsonArray("events")) {
            if (isSubscribing) EventDispatcher.subscribe(element.getAsString());
            else EventDispatcher.unsubscribe(element.getAsString());
        }
    }
}