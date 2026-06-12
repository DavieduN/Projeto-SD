package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class CrosshairExtractor implements Extractor {

    @Override
    public String getName() {
        return "crosshair";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        if (hit == null) return;

        JsonObject crosshair = new JsonObject();

        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult blockHit = (BlockHitResult) hit;
            crosshair.addProperty("type", "block");
            crosshair.addProperty("x", blockHit.getBlockPos().getX());
            crosshair.addProperty("y", blockHit.getBlockPos().getY());
            crosshair.addProperty("z", blockHit.getBlockPos().getZ());
            crosshair.addProperty("side", blockHit.getSide().asString());

        } else if (hit.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) hit;
            crosshair.addProperty("type", "entity");
            crosshair.addProperty("entity_uuid", entityHit.getEntity().getUuidAsString());

            crosshair.addProperty("hit_x", entityHit.getPos().x);
            crosshair.addProperty("hit_y", entityHit.getPos().y);
            crosshair.addProperty("hit_z", entityHit.getPos().z);

        } else {
            crosshair.addProperty("type", "miss");
        }

        root.add(getName(), crosshair);
    }
}