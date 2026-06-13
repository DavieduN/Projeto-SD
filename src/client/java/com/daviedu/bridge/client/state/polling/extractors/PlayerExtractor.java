package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.network.rmi.MinecraftTelemetryImpl;
import com.daviedu.bridge.client.network.rmi.dto.PlayerDataDTO;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

public class PlayerExtractor implements Extractor {

    @Override
    public String getName() {
        return "player";
    }

    @Override
    public void extractInto(MinecraftTelemetryImpl cache, MinecraftClient client) {
        if (client.player == null) return;

        PlayerDataDTO dto = new PlayerDataDTO();

        dto.health = client.player.getHealth();
        dto.maxHealth = client.player.getMaxHealth();
        dto.absorption = client.player.getAbsorptionAmount();
        dto.armor = client.player.getArmor();
        dto.armorToughness = client.player.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);

        dto.food = client.player.getHungerManager().getFoodLevel();
        dto.saturation = client.player.getHungerManager().getSaturationLevel();
        dto.air = client.player.getAir();
        dto.xpLevel = client.player.experienceLevel;
        dto.xpProgress = client.player.experienceProgress;

        dto.x = client.player.getX();
        dto.y = client.player.getY();
        dto.z = client.player.getZ();
        dto.yaw = client.player.getYaw();
        dto.pitch = client.player.getPitch();
        dto.headYaw = client.player.getHeadYaw();

        Box bbox = client.player.getBoundingBox();
        dto.bboxMinX = bbox.minX;
        dto.bboxMinY = bbox.minY;
        dto.bboxMinZ = bbox.minZ;
        dto.bboxMaxX = bbox.maxX;
        dto.bboxMaxY = bbox.maxY;
        dto.bboxMaxZ = bbox.maxZ;

        Vec3d vel = client.player.getVelocity();
        dto.velX = vel.x;
        dto.velY = vel.y;
        dto.velZ = vel.z;

        dto.isSneaking = client.player.isSneaking();
        dto.isSprinting = client.player.isSprinting();
        dto.isSwimming = client.player.isSwimming();
        dto.isFlying = client.player.getAbilities().flying;
        dto.isOnGround = client.player.isOnGround();
        dto.isInWater = client.player.isTouchingWater();
        dto.isInLava = client.player.isInLava();
        dto.isOnFire = client.player.isOnFire();

        if (client.player.hasVehicle() && client.player.getVehicle() != null) {
            dto.mountId = client.player.getVehicle().getUuidAsString();
        } else {
            dto.mountId = null;
        }

        ItemCooldownManager cooldownManager = client.player.getItemCooldownManager();
        Map<Item, ?> cooldowns = ((com.daviedu.bridge.client.mixin.ItemCooldownManagerAccessor) cooldownManager).getEntries();

        dto.cooldowns = new HashMap<>();
        if (!cooldowns.isEmpty()) {
            for (Item item : cooldowns.keySet()) {
                float progress = cooldownManager.getCooldownProgress(item.getDefaultStack(), 0.0f);
                if (progress > 0) {
                    dto.cooldowns.put(net.minecraft.registry.Registries.ITEM.getId(item).toString(), progress);
                }
            }
        }

        cache.updatePlayerData(dto);
    }
}