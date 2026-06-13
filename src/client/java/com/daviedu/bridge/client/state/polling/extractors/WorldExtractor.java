package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.network.rmi.MinecraftTelemetryImpl;
import com.daviedu.bridge.client.network.rmi.dto.WorldDataDTO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;

public class WorldExtractor implements Extractor {

    @Override
    public String getName() {
        return "world";
    }

    @Override
    public void extractInto(MinecraftTelemetryImpl cache, MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        WorldDataDTO dto = new WorldDataDTO();
        BlockPos playerPos = client.player.getBlockPos();

        dto.time = client.world.getTime();
        dto.timeOfDay = client.world.getTimeOfDay();
        dto.isRaining = client.world.isRaining();
        dto.isThundering = client.world.isThundering();
        dto.rainGradient = client.world.getRainGradient(1.0f);

        dto.dimension = client.world.getRegistryKey().getValue().toString();

        dto.biome = client.world.getBiome(playerPos).getKey()
                .map(k -> k.getValue().toString())
                .orElse("unknown");

        dto.lightSky = client.world.getLightLevel(LightType.SKY, playerPos);
        dto.lightBlock = client.world.getLightLevel(LightType.BLOCK, playerPos);
        dto.lightTotal = client.world.getLightLevel(playerPos);

        cache.updateWorldData(dto);
    }
}