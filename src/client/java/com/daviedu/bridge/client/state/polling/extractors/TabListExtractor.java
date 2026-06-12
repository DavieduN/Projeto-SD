package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;

public class TabListExtractor implements Extractor {

    @Override
    public String getName() {
        return "tab_list";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.getNetworkHandler() == null) return;

        JsonArray players = new JsonArray();

        for (PlayerListEntry entry : client.getNetworkHandler().getPlayerList()) {
            JsonObject playerInfo = new JsonObject();

            playerInfo.addProperty("name", entry.getProfile().name());

            if (entry.getDisplayName() != null) {
                playerInfo.addProperty("display_name", entry.getDisplayName().getString());
            }

            playerInfo.addProperty("ping", entry.getLatency());

            if (entry.getGameMode() != null) {
                playerInfo.addProperty("gamemode", entry.getGameMode().name());
            }

            players.add(playerInfo);
        }

        root.add(getName(), players);
    }
}