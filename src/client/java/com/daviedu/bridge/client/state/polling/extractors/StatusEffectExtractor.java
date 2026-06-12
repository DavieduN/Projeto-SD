package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;

public class StatusEffectExtractor implements Extractor {

    @Override
    public String getName() {
        return "effects";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.player == null) return;

        JsonArray effectsArray = new JsonArray();

        for (StatusEffectInstance effect : client.player.getActiveStatusEffects().values()) {
            JsonObject effectJson = new JsonObject();

            net.minecraft.util.Identifier id = Registries.STATUS_EFFECT.getId(effect.getEffectType().value());
            effectJson.addProperty("id", id != null ? id.toString() : "unknown");

            effectJson.addProperty("amplifier", effect.getAmplifier());
            effectJson.addProperty("duration", effect.getDuration());
            effectJson.addProperty("is_ambient", effect.isAmbient());

            effectsArray.add(effectJson);
        }

        root.add(getName(), effectsArray);
    }
}