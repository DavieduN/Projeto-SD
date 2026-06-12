package com.daviedu.bridge.client.state.polling.extractors;

import com.daviedu.bridge.client.state.polling.extractors.Extractor;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;

public class EntityExtractor implements Extractor {

    @Override
    public String getName() {
        return "entities";
    }

    @Override
    public void extractInto(JsonObject root, MinecraftClient client) {
        if (client.world == null || client.player == null) return;

        JsonArray entitiesArray = new JsonArray();
        float scanRadius = 50.0f;

        for (Entity entity : client.world.getEntities()) {
            if (entity.equals(client.player)) continue;

            if (client.player.distanceTo(entity) <= scanRadius) {
                JsonObject entityData = new JsonObject();

                entityData.addProperty("distance", client.player.distanceTo(entity));
                entityData.addProperty("uuid", entity.getUuidAsString());
                entityData.addProperty("type", Registries.ENTITY_TYPE.getId(entity.getType()).toString());
                entityData.addProperty("x", entity.getX());
                entityData.addProperty("y", entity.getY());
                entityData.addProperty("z", entity.getZ());
                entityData.addProperty("pitch", entity.getPitch());
                entityData.addProperty("yaw", entity.getYaw());

                // ==========================================
                // 1. UNIVERSAL ENTITY DATA (Physics & State)
                // ==========================================
                entityData.addProperty("is_on_ground", entity.isOnGround());
                entityData.addProperty("is_sneaking", entity.isSneaking());
                entityData.addProperty("is_sprinting", entity.isSprinting());
                entityData.addProperty("is_swimming", entity.isSwimming());
                entityData.addProperty("is_glowing", entity.isGlowing());
                entityData.addProperty("is_invisible", entity.isInvisible());

                if (entity.hasCustomName() && entity.getCustomName() != null) {
                    entityData.addProperty("custom_name", entity.getCustomName().getString());
                } else if (entity.getName() != null) {
                    entityData.addProperty("name", entity.getName().getString());
                }

                // Velocity (Crucial for aiming/leading targets)
                net.minecraft.util.math.Vec3d vel = entity.getVelocity();
                entityData.addProperty("vx", vel.x);
                entityData.addProperty("vy", vel.y);
                entityData.addProperty("vz", vel.z);

                // Hitbox Dimensions (Crucial for pathfinding)
                net.minecraft.util.math.Box box = entity.getBoundingBox();
                entityData.addProperty("hitbox_width", box.getLengthX());
                entityData.addProperty("hitbox_height", box.getLengthY());


                // ==========================================
                // 2. THE WATERFALL (Type-Specific Data)
                // ==========================================

                // A. Living Entities (Mobs, Players, Animals)
                if (entity instanceof net.minecraft.entity.LivingEntity living) {
                    entityData.addProperty("health", living.getHealth());
                    entityData.addProperty("max_health", living.getMaxHealth());
                    entityData.addProperty("armor", living.getArmor());

                    // What are they holding?
                    net.minecraft.item.ItemStack mainHand = living.getMainHandStack();
                    if (!mainHand.isEmpty()) {
                        entityData.addProperty("main_hand", net.minecraft.registry.Registries.ITEM.getId(mainHand.getItem()).toString());
                    }

                    // Are they a baby? (Zombies, Animals)
                    entityData.addProperty("is_baby", living.isBaby());
                }

                // B. Dropped Items on the Ground
                else if (entity instanceof net.minecraft.entity.ItemEntity itemEntity) {
                    net.minecraft.item.ItemStack stack = itemEntity.getStack();
                    entityData.addProperty("item_id", net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString());
                    entityData.addProperty("item_count", stack.getCount());
                }

                // C. Projectiles (Arrows, Fireballs)
                else if (entity instanceof net.minecraft.entity.projectile.ProjectileEntity projectile) {
                    // Who shot it? (Returns UUID string or null)
                    if (projectile.getOwner() != null) {
                        entityData.addProperty("owner_uuid", projectile.getOwner().getUuidAsString());
                    }
                }

                entitiesArray.add(entityData);
            }
        }

        root.add(getName(), entitiesArray);
    }
}