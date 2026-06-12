package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.util.ItemSerializer;
import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

public class InventoryExtractor implements Extractor {

    @Override
    public String getName() {
        return "inventory";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.player == null) return;

        JsonObject inventory = new JsonObject();
        inventory.addProperty("selected_slot", client.player.getInventory().getSelectedSlot());

        // 1. Hotbar & Main Inventory (Slots 0 - 35)
        JsonArray mainInv = new JsonArray();
        for (int i = 0; i < client.player.getInventory().getMainStacks().size(); i++) {
            ItemStack stack = client.player.getInventory().getMainStacks().get(i);
            if (!stack.isEmpty()) {
                mainInv.add(ItemSerializer.serialize(stack, i));
            }
        }
        inventory.add("main", mainInv);

        // 2. Armor (Slots 0=Boots, 1=Leggings, 2=Chestplate, 3=Helmet)
        JsonArray armorInv = new JsonArray();
        net.minecraft.entity.EquipmentSlot[] armorSlots = {
                net.minecraft.entity.EquipmentSlot.HEAD,
                net.minecraft.entity.EquipmentSlot.CHEST,
                net.minecraft.entity.EquipmentSlot.LEGS,
                net.minecraft.entity.EquipmentSlot.FEET
        };
        for (int i = 0; i < armorSlots.length; i++) {
            // getEquippedStack bypasses the Inventory object entirely
            net.minecraft.item.ItemStack stack = client.player.getEquippedStack(armorSlots[i]);
            if (!stack.isEmpty()) {
                armorInv.add(ItemSerializer.serialize(stack, i));
            }
        }
        inventory.add("armor", armorInv);

        // 3. Offhand
        ItemStack offHandStack = client.player.getOffHandStack();
        if (!offHandStack.isEmpty()) {
            inventory.add("offhand", ItemSerializer.serialize(offHandStack, 0));
        }

        // 4. The Cursor Stack
        if (client.player.currentScreenHandler != null) {
            ItemStack cursorStack = client.player.currentScreenHandler.getCursorStack();
            if (!cursorStack.isEmpty()) {
                inventory.add("cursor", ItemSerializer.serialize(cursorStack, null));
            }
        }

        root.add(getName(), inventory);
    }
}