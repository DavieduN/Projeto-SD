package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.mixin.BossBarHudAccessor;
import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ClientBossBar;

import java.util.Map;
import java.util.UUID;

public class BossBarExtractor implements Extractor {

    @Override
    public String getName() {
        return "boss_bars";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.inGameHud == null) return;

        JsonArray barsArray = new JsonArray();
        Map<UUID, ClientBossBar> bossBars = ((BossBarHudAccessor) client.inGameHud.getBossBarHud()).getBossBars();

        for (ClientBossBar bar : bossBars.values()) {
            JsonObject barData = new JsonObject();
            barData.addProperty("name", bar.getName().getString());
            barData.addProperty("percent", bar.getPercent()); // 0.0 to 1.0
            barData.addProperty("color", bar.getColor().getName());
            barsArray.add(barData);
        }

        if (!barsArray.isEmpty()) root.add(getName(), barsArray);
    }
}