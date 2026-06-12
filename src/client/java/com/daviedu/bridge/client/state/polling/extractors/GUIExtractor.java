package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.util.ItemSerializer;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import com.daviedu.bridge.client.state.polling.extractors.Extractor;

public class GUIExtractor implements Extractor {

    @Override
    public String getName() {
        return "gui";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        JsonObject gui = new JsonObject();

        if (client.currentScreen != null) {
            gui.addProperty("is_open", true);
            gui.addProperty("title", client.currentScreen.getTitle().getString());
            gui.addProperty("class_name", client.currentScreen.getClass().getSimpleName());

            if (client.currentScreen instanceof HandledScreen<?> handledScreen) {
                JsonArray containerItems = new JsonArray();

                for (Slot slot : handledScreen.getScreenHandler().slots) {
                    if (slot.hasStack()) {
                        containerItems.add(ItemSerializer.serialize(slot.getStack(), slot.id));
                    }
                }
                gui.add("container_slots", containerItems);
            }
        } else {
            gui.addProperty("is_open", false);
        }

        root.add(getName(), gui);
    }
}