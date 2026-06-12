package com.daviedu.bridge.client.mixin;

import com.daviedu.bridge.client.state.events.EventDispatcher;
import com.google.gson.JsonObject;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    // 1. Intercept Standard Location-Based Sounds
    @Inject(method = "onPlaySound", at = @At("HEAD"))
    private void onPlaySoundPacket(PlaySoundS2CPacket packet, CallbackInfo ci) {
        try {
            JsonObject data = new JsonObject();
            data.addProperty("id", packet.getSound().value().id().toString());
            data.addProperty("x", packet.getX());
            data.addProperty("y", packet.getY());
            data.addProperty("z", packet.getZ());
            data.addProperty("volume", packet.getVolume());
            data.addProperty("pitch", packet.getPitch());

            EventDispatcher.dispatch("sound_played", data);
        } catch (Exception ignored) {}
    }

    // 2. Intercept Sounds Attached to Mobs/Players
    @Inject(method = "onPlaySoundFromEntity", at = @At("HEAD"))
    private void onPlayEntitySoundPacket(PlaySoundFromEntityS2CPacket packet, CallbackInfo ci) {
        try {
            JsonObject data = new JsonObject();
            data.addProperty("id", packet.getSound().value().id().toString());

            net.minecraft.client.world.ClientWorld world = net.minecraft.client.MinecraftClient.getInstance().world;
            if (world == null) return;
            Entity entity = world.getEntityById(packet.getEntityId());

            if (entity != null) {
                data.addProperty("x", entity.getX());
                data.addProperty("y", entity.getY());
                data.addProperty("z", entity.getZ());
            } else {
                data.addProperty("x", 0.0);
                data.addProperty("y", 0.0);
                data.addProperty("z", 0.0);
            }

            data.addProperty("volume", packet.getVolume());
            data.addProperty("pitch", packet.getPitch());

            EventDispatcher.dispatch("sound_played", data);
        } catch (Exception ignored) {}
    }
}