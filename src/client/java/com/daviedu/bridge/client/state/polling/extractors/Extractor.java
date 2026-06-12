package com.daviedu.bridge.client.state.polling.extractors;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;

public interface Extractor {
    String getName();
    void extractInto(JsonObject root, MinecraftClient client);
}