package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

public class WorldExtractor implements Extractor {

    @Override
    public String getName() {
        return "world";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        JsonObject worldData = new JsonObject();
        BlockPos playerPos = client.player.getBlockPos();

        // 1. Time & Weather
        worldData.addProperty("time", client.world.getTime());
        worldData.addProperty("time_of_day", client.world.getTimeOfDay());
        worldData.addProperty("is_raining", client.world.isRaining());
        worldData.addProperty("is_thundering", client.world.isThundering());
        worldData.addProperty("rain_gradient", client.world.getRainGradient(1.0f));

        // 2. Location Context
        worldData.addProperty("dimension", client.world.getRegistryKey().getValue().toString());

        client.world.getBiome(playerPos).getKey().ifPresent(biomeKey ->
                worldData.addProperty("biome", biomeKey.getValue().toString())
        );

        // 3. Lighting Metrics
        JsonObject light = new JsonObject();
        light.addProperty("sky", client.world.getLightLevel(LightType.SKY, playerPos));
        light.addProperty("block", client.world.getLightLevel(LightType.BLOCK, playerPos));
        light.addProperty("total", client.world.getLightLevel(playerPos));
        worldData.add("light_levels", light);

        root.add(getName(), worldData);
    }
}