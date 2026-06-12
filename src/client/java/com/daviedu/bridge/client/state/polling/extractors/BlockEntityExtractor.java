package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;

public class BlockEntityExtractor implements Extractor {

    @Override
    public String getName() {
        return "block_entities";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        JsonArray blocksArray = new JsonArray();
        ChunkPos center = client.player.getChunkPos();
        int chunkRadius = 2;

        for (int x = -chunkRadius; x <= chunkRadius; x++) {
            for (int z = -chunkRadius; z <= chunkRadius; z++) {
                WorldChunk chunk = client.world.getChunk(center.x + x, center.z + z);

                if (chunk != null) {
                    for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                        BlockPos pos = blockEntity.getPos();

                        JsonObject blockData = new JsonObject();
                        net.minecraft.util.Identifier id = Registries.BLOCK_ENTITY_TYPE.getId(blockEntity.getType());
                        blockData.addProperty("type", id != null ? id.toString() : "minecraft:unknown");
                        blockData.addProperty("x", pos.getX());
                        blockData.addProperty("y", pos.getY());
                        blockData.addProperty("z", pos.getZ());

                        // Get player coordinates (Highly stable primitive methods)
                        double px = client.player.getX();
                        double py = client.player.getY();
                        double pz = client.player.getZ();

                        // Get block entity coordinates (Add 0.5 to target the center of the block)
                        double bx = blockEntity.getPos().getX() + 0.5;
                        double by = blockEntity.getPos().getY() + 0.5;
                        double bz = blockEntity.getPos().getZ() + 0.5;

                        double distance = Math.sqrt(Math.pow(px - bx, 2) + Math.pow(py - by, 2) + Math.pow(pz - bz, 2));
                        blockData.addProperty("distance", distance);

                        try {
                            NbtCompound nbt = blockEntity.createNbt(client.world.getRegistryManager());
                            Dynamic<net.minecraft.nbt.NbtElement> dynamic = new Dynamic<>(NbtOps.INSTANCE, nbt);
                            JsonElement nativeJson = dynamic.convert(JsonOps.INSTANCE).getValue();

                            if (nativeJson.isJsonObject()) {
                                blockData.add("nbt", nativeJson.getAsJsonObject());
                            }
                        } catch (Exception e) {

                        }

                        blocksArray.add(blockData);
                    }
                }
            }
        }

        if (!blocksArray.isEmpty()) {
            root.add(getName(), blocksArray);
        }
    }
}