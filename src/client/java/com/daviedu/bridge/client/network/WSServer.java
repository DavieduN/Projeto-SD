package com.daviedu.bridge.client.network;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import java.net.InetSocketAddress;

public class WSServer extends WebSocketServer {

    public WSServer(int port) {
        super(new InetSocketAddress(port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        System.out.println("[Bridge] External connection!");
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        System.out.println("[Bridge] External disconnected.");
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        CommandRouter.handle(message);
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        System.err.println("[Bridge] WebSocket Error: " + ex.getMessage());
    }

    @Override
    public void onStart() {
        System.out.println("[Bridge] WebSocket Server started on port: " + getPort());
    }
}