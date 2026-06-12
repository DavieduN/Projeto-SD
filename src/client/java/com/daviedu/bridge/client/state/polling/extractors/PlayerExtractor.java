package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Map;

public class PlayerExtractor implements Extractor {

    @Override
    public String getName() {
        return "player";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.player == null) return;

        JsonObject player = new JsonObject();

        // 1. Health & Defense
        player.addProperty("health", client.player.getHealth());
        player.addProperty("max_health", client.player.getMaxHealth());
        player.addProperty("absorption", client.player.getAbsorptionAmount());
        player.addProperty("armor", client.player.getArmor());
        // Using getAttributeValue for toughness ensures we get the exact correct number
        player.addProperty("armor_toughness", client.player.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS));

        // 2. Stamina
        player.addProperty("food", client.player.getHungerManager().getFoodLevel());
        player.addProperty("saturation", client.player.getHungerManager().getSaturationLevel());
        player.addProperty("air", client.player.getAir());
        player.addProperty("xp_level", client.player.experienceLevel);
        player.addProperty("xp_progress", client.player.experienceProgress);

        // 3. Position & Rotation
        player.addProperty("x", client.player.getX());
        player.addProperty("y", client.player.getY());
        player.addProperty("z", client.player.getZ());
        player.addProperty("yaw", client.player.getYaw());
        player.addProperty("pitch", client.player.getPitch());
        player.addProperty("head_yaw", client.player.getHeadYaw());

        // Bounding Box
        Box bbox = client.player.getBoundingBox();
        JsonObject boxJson = new JsonObject();
        boxJson.addProperty("min_x", bbox.minX);
        boxJson.addProperty("min_y", bbox.minY);
        boxJson.addProperty("min_z", bbox.minZ);
        boxJson.addProperty("max_x", bbox.maxX);
        boxJson.addProperty("max_y", bbox.maxY);
        boxJson.addProperty("max_z", bbox.maxZ);
        player.add("bounding_box", boxJson);

        // 4. Momentum / Velocity
        Vec3d vel = client.player.getVelocity();
        JsonObject velocity = new JsonObject();
        velocity.addProperty("x", vel.x);
        velocity.addProperty("y", vel.y);
        velocity.addProperty("z", vel.z);
        player.add("velocity", velocity);

        // 5. Conditions & States
        JsonObject states = new JsonObject();
        states.addProperty("is_sneaking", client.player.isSneaking());
        states.addProperty("is_sprinting", client.player.isSprinting());
        states.addProperty("is_swimming", client.player.isSwimming());
        states.addProperty("is_flying", client.player.getAbilities().flying);
        states.addProperty("is_on_ground", client.player.isOnGround());
        states.addProperty("is_in_water", client.player.isTouchingWater());
        states.addProperty("is_in_lava", client.player.isInLava());
        states.addProperty("is_on_fire", client.player.isOnFire());

        if (client.player.hasVehicle() && client.player.getVehicle() != null) {
            states.addProperty("mount_id", client.player.getVehicle().getUuidAsString());
        } else {
            states.addProperty("mount_id", (String) null);
        }
        player.add("states", states);

        // 6. Item Cooldowns
        ItemCooldownManager cooldownManager = client.player.getItemCooldownManager();
        Map<Item, ?> cooldowns = ((com.daviedu.bridge.client.mixin.ItemCooldownManagerAccessor) cooldownManager).getEntries();

        if (!cooldowns.isEmpty()) {
            JsonObject cooldownData = new JsonObject();
            for (net.minecraft.item.Item item : cooldowns.keySet()) {
                // getCooldownProgress returns a float from 0.0 to 1.0
                float progress = cooldownManager.getCooldownProgress(item.getDefaultStack(), 0.0f);
                if (progress > 0) {
                    cooldownData.addProperty(net.minecraft.registry.Registries.ITEM.getId(item).toString(), progress);
                }
            }
            if (!cooldownData.isEmpty()) player.add("cooldowns", cooldownData);
        }

        root.add(getName(), player);
    }
}