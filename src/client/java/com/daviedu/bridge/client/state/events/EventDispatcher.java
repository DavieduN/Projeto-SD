package com.daviedu.bridge.client.state.events;

import com.daviedu.bridge.client.network.TCPServer;
import com.google.gson.JsonObject;

import java.util.HashSet;
import java.util.Set;

public class EventDispatcher {

    private static TCPServer tcpServer;
    private static final Set<String> ACTIVE_EVENTS = new HashSet<>();

    public static void init(TCPServer server) {
        tcpServer = server;
    }

    public static void subscribe(String eventName) {
        ACTIVE_EVENTS.add(eventName);
        System.out.println("[Bridge-Events] Subscribed to event: " + eventName);
    }

    public static void unsubscribe(String eventName) {
        ACTIVE_EVENTS.remove(eventName);
        System.out.println("[Bridge-Events] Unsubscribed from event: " + eventName);
    }

    public static void dispatch(String eventName, JsonObject data) {
        if (tcpServer == null || !ACTIVE_EVENTS.contains(eventName)) {
            return;
        }

        JsonObject payload = new JsonObject();
        payload.addProperty("type", "event");
        payload.addProperty("event_name", eventName);
        payload.add("data", data);

        tcpServer.broadcast(payload.toString());
    }
}