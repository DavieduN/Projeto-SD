package com.daviedu.bridge.client.network.rmi;

import com.daviedu.bridge.client.network.rmi.dto.PlayerDataDTO;
import com.daviedu.bridge.client.network.rmi.dto.WorldDataDTO;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class MinecraftTelemetryImpl extends UnicastRemoteObject implements MinecraftTelemetry {
    private static final long serialVersionUID = 1L;

    private PlayerDataDTO playerData = null;
    private WorldDataDTO worldData = null;

    public MinecraftTelemetryImpl() throws RemoteException {
        super();
    }

    public synchronized void updatePlayerData(PlayerDataDTO data) {
        this.playerData = data;
    }

    public synchronized void updateWorldData(WorldDataDTO data) {
        this.worldData = data;
    }

    @Override
    public synchronized PlayerDataDTO getPlayerData() throws RemoteException {
        return playerData;
    }

    @Override
    public synchronized WorldDataDTO getWorldData() throws RemoteException {
        return worldData;
    }
}