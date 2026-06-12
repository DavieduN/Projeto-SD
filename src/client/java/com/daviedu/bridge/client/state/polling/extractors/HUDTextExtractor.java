package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.mixin.InGameHudAccessor;
import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

// deprecated
public class HUDTextExtractor implements Extractor {

    @Override
    public String getName() {
        return "hud_text";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.inGameHud == null) return;

        JsonObject hud = new JsonObject();
        InGameHudAccessor accessor = (InGameHudAccessor) client.inGameHud;

        Text actionBar = accessor.getOverlayMessage();
        if (actionBar != null) hud.addProperty("action_bar", actionBar.getString());

        Text title = accessor.getTitle();
        if (title != null) hud.addProperty("title", title.getString());

        Text subtitle = accessor.getSubtitle();
        if (subtitle != null) hud.addProperty("subtitle", subtitle.getString());

        if (!hud.isEmpty()) root.add(getName(), hud);
    }
}