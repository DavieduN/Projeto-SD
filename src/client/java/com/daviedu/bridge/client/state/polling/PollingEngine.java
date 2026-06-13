package com.daviedu.bridge.client.state.polling;

import com.daviedu.bridge.client.BridgeClient;
import com.daviedu.bridge.client.network.rmi.MinecraftTelemetryImpl;
import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import net.minecraft.client.MinecraftClient;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PollingEngine {

    private static final Map<String, Extractor> ALL_EXTRACTORS = new HashMap<>();
    private static final Set<String> ACTIVE_MODULES = new HashSet<>();

    public static void register(Extractor extractor) {
        ALL_EXTRACTORS.put(extractor.getName(), extractor);
    }

    public static void subscribe(String module) {
        if (ALL_EXTRACTORS.containsKey(module)) {
            ACTIVE_MODULES.add(module);
            System.out.println("[Bridge-Polling] Subscribed to: " + module);
        }
    }

    public static void unsubscribe(String module) {
        ACTIVE_MODULES.remove(module);
        System.out.println("[Bridge-Polling] Unsubscribed from: " + module);
    }

    public static void tick(MinecraftClient client) {
        if (client.player == null || client.world == null || ACTIVE_MODULES.isEmpty()) {
            return;
        }

        if (BridgeClient.getRmiServer() == null || BridgeClient.getRmiServer().getTelemetryService() == null) {
            return;
        }

        MinecraftTelemetryImpl cache = BridgeClient.getRmiServer().getTelemetryService();

        for (String moduleName : ACTIVE_MODULES) {
            Extractor extractor = ALL_EXTRACTORS.get(moduleName);
            if (extractor != null) {
                extractor.extractInto(cache, client);
            }
        }
    }
}