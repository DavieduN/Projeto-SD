package com.daviedu.bridge.client.network.rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIServer {
    private Registry registry;
    private MinecraftTelemetryImpl telemetryService;
    private final int port;

    public RMIServer(int port) {
        this.port = port;
    }

    public void start() {
        try {
            registry = LocateRegistry.createRegistry(port);

            telemetryService = new MinecraftTelemetryImpl();

            registry.rebind("MinecraftTelemetry", telemetryService);

            System.out.println("[Bridge-RMI] Servidor RMI registrado e ativo na porta: " + port);
        } catch (Exception e) {
            System.err.println("[Bridge-RMI] Falha crítica ao iniciar RMI: " + e.getMessage());
        }
    }

    public MinecraftTelemetryImpl getTelemetryService() {
        return telemetryService;
    }

    public void stop() {
        try {
            if (registry != null) {
                registry.unbind("MinecraftTelemetry");
                System.out.println("[Bridge-RMI] Serviço RMI encerrado.");
            }
        } catch (Exception ignored) {}
    }
}