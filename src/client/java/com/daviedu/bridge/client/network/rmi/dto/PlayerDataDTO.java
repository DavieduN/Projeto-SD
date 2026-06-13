package com.daviedu.bridge.client.network.rmi.dto;

import java.io.Serializable;
import java.util.Map;

public class PlayerDataDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public float health;
    public float maxHealth;
    public float absorption;
    public int armor;
    public double armorToughness;

    public int food;
    public float saturation;
    public int air;
    public int xpLevel;
    public float xpProgress;

    public double x, y, z;
    public float yaw, pitch, headYaw;
    public double bboxMinX, bboxMinY, bboxMinZ, bboxMaxX, bboxMaxY, bboxMaxZ;

    public double velX, velY, velZ;

    public boolean isSneaking, isSprinting, isSwimming, isFlying;
    public boolean isOnGround, isInWater, isInLava, isOnFire;
    public String mountId;

    public Map<String, Float> cooldowns;
}