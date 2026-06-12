package com.daviedu.bridge.client.mixin;

import com.daviedu.bridge.client.state.events.EventDispatcher;
import com.google.gson.JsonObject;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.client.particle.Particle;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {

    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("HEAD"))
    private void onAddParticle(ParticleEffect parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, CallbackInfoReturnable<Particle> cir) {

        JsonObject data = new JsonObject();
        net.minecraft.util.Identifier id = Registries.PARTICLE_TYPE.getId(parameters.getType());
        String particleId = (id != null) ? id.toString() : "unknown";

        data.addProperty("id", particleId);
        data.addProperty("x", x);
        data.addProperty("y", y);
        data.addProperty("z", z);

        EventDispatcher.dispatch("particle_spawned", data);
    }
}