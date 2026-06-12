package com.daviedu.bridge.client.state.polling.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.Registries;

public class ItemSerializer {

    public static JsonObject serialize(ItemStack stack, Integer slotIndex) {
        JsonObject itemData = new JsonObject();

        if (slotIndex != null) {
            itemData.addProperty("slot", slotIndex);
        }

        if (stack.isEmpty()) {
            itemData.addProperty("id", "minecraft:air");
            itemData.addProperty("count", 0);
            return itemData;
        }

        try {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null) return basicFallback(stack, itemData);

            RegistryOps<JsonElement> ops = client.world.getRegistryManager().getOps(JsonOps.INSTANCE);

            JsonElement nativeJson = ItemStack.CODEC.encodeStart(ops, stack).getOrThrow();

            if (nativeJson.isJsonObject()) {
                JsonObject nativeObj = nativeJson.getAsJsonObject();
                for (String key : nativeObj.keySet()) {
                    itemData.add(key, nativeObj.get(key));
                }
            }

        } catch (Exception e) {
            return basicFallback(stack, itemData);
        }

        return itemData;
    }

    private static JsonObject basicFallback(ItemStack stack, JsonObject itemData) {
        itemData.addProperty("id", Registries.ITEM.getId(stack.getItem()).toString());
        itemData.addProperty("count", stack.getCount());
        return itemData;
    }
}