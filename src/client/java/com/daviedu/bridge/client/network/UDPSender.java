package com.daviedu.bridge.client.network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class UDPSender {
    private static DatagramSocket socket;
    private static InetAddress targetAddress;
    private static int targetPort;

    public static void init() {
        try {
            socket = new DatagramSocket(); // Porta aleatória local
            System.out.println("[Bridge-UDP] Socket UDP pronto para envio.");
        } catch (Exception e) {
            System.err.println("[Bridge-UDP] Erro ao iniciar: " + e.getMessage());
        }
    }

    public static void setTarget(InetAddress address, int port) {
        targetAddress = address;
        targetPort = port;
        System.out.println("[Bridge-UDP] Alvo configurado para: " + address.getHostAddress() + ":" + port);
    }

    public static void send(String payload) {
        if (socket == null || targetAddress == null) return;

        try {
            byte[] buffer = payload.getBytes(StandardCharsets.UTF_8);
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length, targetAddress, targetPort);
            socket.send(packet);
        } catch (Exception e) {
            System.err.println("[Bridge-UDP] Falha ao enviar pacote: " + e.getMessage());
        }
    }
}