package com.daviedu.bridge.client.state.polling.extractors;

import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;

public class ConfigExtractor implements Extractor {

    @Override
    public String getName() {
        return "config";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.options == null) return;

        JsonObject config = new JsonObject();

        // Visual Settings
        config.addProperty("fov", client.options.getFov().getValue());
        config.addProperty("render_distance", client.options.getClampedViewDistance());
        config.addProperty("gui_scale", client.options.getGuiScale().getValue());

        root.add(getName(), config);
    }
}