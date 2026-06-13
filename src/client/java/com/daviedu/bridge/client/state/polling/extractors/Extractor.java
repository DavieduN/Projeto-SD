package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.network.rmi.MinecraftTelemetryImpl;
import net.minecraft.client.MinecraftClient;

public interface Extractor {
    String getName();
    void extractInto(MinecraftTelemetryImpl cache, MinecraftClient client);
}