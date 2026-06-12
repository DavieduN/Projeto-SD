package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public class ServerExtractor implements Extractor {

    @Override
    public String getName() {
        return "server";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        JsonObject serverData = new JsonObject();

        // 1. Connection Info
        ServerInfo currentServer = client.getCurrentServerEntry();
        if (currentServer != null) {
            serverData.addProperty("ip", currentServer.address);
            serverData.addProperty("name", currentServer.name);
            serverData.addProperty("ping", currentServer.ping);
            serverData.addProperty("player_count", currentServer.playerCountLabel != null ? currentServer.playerCountLabel.getString() : "Unknown");
            serverData.addProperty("requires_resource_pack", currentServer.getResourcePackPolicy() == ServerInfo.ResourcePackPolicy.ENABLED);
        } else if (client.isInSingleplayer()) {
            serverData.addProperty("is_singleplayer", true);
        }

        // 2. Server Engine Brand
        if (client.getNetworkHandler() != null) {
            serverData.addProperty("brand", client.getNetworkHandler().getBrand());

        }

        if (!serverData.isEmpty()) root.add(getName(), serverData);
    }
}