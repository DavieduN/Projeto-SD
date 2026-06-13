package com.daviedu.bridge.client.network.rmi;

import com.daviedu.bridge.client.network.rmi.dto.PlayerDataDTO;
import com.daviedu.bridge.client.network.rmi.dto.WorldDataDTO;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MinecraftTelemetry extends Remote {
    PlayerDataDTO getPlayerData() throws RemoteException;
    WorldDataDTO getWorldData() throws RemoteException;
}