package com.daviedu.bridge.client.network.rmi.dto;

import java.io.Serializable;

public class WorldDataDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    public long time;
    public long timeOfDay;
    public boolean isRaining;
    public boolean isThundering;
    public float rainGradient;

    public String dimension;
    public String biome;

    public int lightSky;
    public int lightBlock;
    public int lightTotal;
}